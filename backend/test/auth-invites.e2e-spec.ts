import { INestApplication, ValidationPipe } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { getRepositoryToken } from '@nestjs/typeorm';
import { ThrottlerModule } from '@nestjs/throttler';
import { Repository } from 'typeorm';
import request from 'supertest';
import { AuthController } from '../src/auth/auth.controller';
import { AuthService } from '../src/auth/auth.service';
import { Household } from '../src/auth/entities/household.entity';
import { User } from '../src/auth/entities/user.entity';
import { Subject } from '../src/subjects/entities/subject.entity';
import { FirebaseAuthGuard } from '../src/common/guards/firebase-auth.guard';
import { FirebaseTokenGuard } from '../src/common/guards/firebase-token.guard';
import { InvitesController } from '../src/invites/invites.controller';
import { InvitesService } from '../src/invites/invites.service';
import { HouseholdInvite } from '../src/invites/entities/household-invite.entity';

jest.mock('../src/config/firebase.config', () => ({
  getAuth: () => ({
    setCustomUserClaims: jest.fn().mockResolvedValue(undefined),
    verifyIdToken: jest.fn(async (token: string) => ({ uid: token })),
  }),
}));

describe('Auth and invites flow (e2e)', () => {
  let app: INestApplication;
  let nextId = 1;
  const households: Household[] = [];
  const users: User[] = [];
  const invites: HouseholdInvite[] = [];

  const householdRepo = {
    create: (value: Partial<Household>) => value as Household,
    save: jest.fn(async (value: Household) => {
      if (!value.id) value.id = `household-${nextId++}`;
      households.push(value);
      return value;
    }),
    update: jest.fn(async (id: string, value: Partial<Household>) => {
      const household = households.find((item) => item.id === id);
      if (household) Object.assign(household, value);
      return { affected: household ? 1 : 0 };
    }),
  } as unknown as Repository<Household>;

  const userRepo = {
    create: (value: Partial<User>) => value as User,
    findOne: jest.fn(async ({ where }: { where: Partial<User> }) =>
      users.find(
        (item) =>
          (where.id !== undefined && item.id === where.id) ||
          (where.firebaseUid !== undefined && item.firebaseUid === where.firebaseUid),
      ) ?? null,
    ),
    save: jest.fn(async (value: User) => {
      if (!value.id) value.id = `user-${nextId++}`;
      const index = users.findIndex((item) => item.id === value.id);
      if (index === -1) users.push(value);
      else users[index] = value;
      return value;
    }),
  } as unknown as Repository<User>;

  const subjectRepo = {
    create: (value: Partial<Subject>) => value as Subject,
    save: jest.fn(async (value: Subject) => value),
  } as unknown as Repository<Subject>;

  const inviteRepo = {
    create: (value: Partial<HouseholdInvite>) => value as HouseholdInvite,
    findOne: jest.fn(async ({ where }: { where: Partial<HouseholdInvite> }) => {
      const invite = invites.find((item) => item.token === where.token);
      if (!invite) return null;
      return Object.assign(invite, {
        household: households.find((item) => item.id === invite.householdId),
        inviter: users.find((item) => item.id === invite.invitedBy),
      });
    }),
    save: jest.fn(async (value: HouseholdInvite) => {
      if (!value.id) value.id = `invite-${nextId++}`;
      const index = invites.findIndex((item) => item.id === value.id);
      if (index === -1) invites.push(value);
      else invites[index] = value;
      return value;
    }),
  } as unknown as Repository<HouseholdInvite>;

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({
      imports: [ThrottlerModule.forRoot([{ ttl: 60_000, limit: 100 }])],
      controllers: [AuthController, InvitesController],
      providers: [
        AuthService,
        InvitesService,
        FirebaseAuthGuard,
        FirebaseTokenGuard,
        { provide: getRepositoryToken(Household), useValue: householdRepo },
        { provide: getRepositoryToken(User), useValue: userRepo },
        { provide: getRepositoryToken(Subject), useValue: subjectRepo },
        { provide: getRepositoryToken(HouseholdInvite), useValue: inviteRepo },
      ],
    }).compile();

    app = moduleRef.createNestApplication();
    app.useGlobalPipes(
      new ValidationPipe({ whitelist: true, forbidNonWhitelisted: true, transform: true }),
    );
    await app.init();
  });

  afterAll(async () => {
    await app.close();
  });

  it('registers a household owner, creates and previews an invite, then accepts it', async () => {
    const registration = await request(app.getHttpServer())
      .post('/auth/register')
      .set('Authorization', 'Bearer firebase-owner')
      .send({ householdName: 'Sharma family', displayName: 'Anika', mode: 'family' })
      .expect(200);

    expect(registration.body).toMatchObject({
      userId: 'user-2',
      householdId: 'household-1',
      householdType: 'family',
      role: 'owner',
      created: true,
    });

    const createdInvite = await request(app.getHttpServer())
      .post('/invites')
      .set('Authorization', 'Bearer firebase-owner')
      .send({ inviteeName: 'Ravi' })
      .expect(201);

    const preview = await request(app.getHttpServer())
      .get(`/invites/${createdInvite.body.token}`)
      .expect(200);

    expect(preview.body).toMatchObject({
      householdName: 'Sharma family',
      inviterName: 'Anika',
    });

    const accepted = await request(app.getHttpServer())
      .post(`/invites/${createdInvite.body.token}/accept`)
      .set('Authorization', 'Bearer firebase-member')
      .send({ displayName: 'Ravi' })
      .expect(200);

    expect(accepted.body).toMatchObject({
      userId: 'user-4',
      householdId: 'household-1',
      householdType: 'family',
    });
    expect(invites[0].acceptedBy).toBe('user-4');
    expect(invites[0].acceptedAt).toBeInstanceOf(Date);
  });
});
