import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { DataSource, Repository } from 'typeorm';
import { Household } from './entities/household.entity';
import { User } from './entities/user.entity';
import { Subject } from '../subjects/entities/subject.entity';
import { getAuth } from '../config/firebase.config';

@Injectable()
export class AuthService {
  constructor(
    private readonly dataSource: DataSource,
    @InjectRepository(Household)
    private readonly householdRepo: Repository<Household>,
    @InjectRepository(User)
    private readonly userRepo: Repository<User>,
    @InjectRepository(Subject)
    private readonly subjectRepo: Repository<Subject>,
  ) {}

  async getCurrentUser(firebaseUid: string): Promise<{
    id: string;
    householdId: string;
    displayName: string;
    mode: string;
  } | null> {
    const user = await this.userRepo.findOne({
      where: { firebaseUid },
      relations: { household: true },
    });
    if (!user) return null;

    return {
      id: user.id,
      householdId: user.householdId,
      displayName: user.displayName,
      mode: user.household?.type ?? 'family',
    };
  }

  async upsertUser(
    firebaseUid: string,
    householdName: string,
    displayName: string,
    mode: 'individual' | 'family' = 'family',
  ): Promise<{ user: User; householdType: string; created: boolean }> {
    const existing = await this.userRepo.findOne({
      where: { firebaseUid },
      relations: { household: true },
    });

    if (existing) {
      if (!existing.displayName || existing.displayName === 'Family member') {
        existing.displayName = displayName;
        await this.userRepo.save(existing);
      }
      return {
        user: existing,
        householdType: existing.household?.type ?? 'family',
        created: false,
      };
    }

    try {
      const result = await this.dataSource.transaction(async (manager) => {
        const households = manager.getRepository(Household);
        const users = manager.getRepository(User);
        const subjects = manager.getRepository(Subject);

        const household = households.create({ name: householdName, type: mode });
        await households.save(household);

        const user = users.create({
          firebaseUid,
          householdId: household.id,
          role: 'owner',
          displayName,
        });
        await users.save(user);

        if (mode === 'individual') {
          const self = subjects.create({
            householdId: household.id,
            name: displayName,
          });
          await subjects.save(self);
        }

        return { user, householdId: household.id };
      });

      await getAuth().setCustomUserClaims(firebaseUid, {
        household_id: result.householdId,
      });

      return { user: result.user, householdType: mode, created: true };
    } catch (error) {
      // The transaction rolls back the losing request's household and subject.
      // PostgreSQL aborts the transaction on a unique violation, so re-read outside it.
      if ((error as { code?: string })?.code !== '23505') throw error;

      const racedUser = await this.userRepo.findOne({
        where: { firebaseUid },
        relations: { household: true },
      });
      if (!racedUser) throw error;

      if (!racedUser.displayName || racedUser.displayName === 'Family member') {
        racedUser.displayName = displayName;
        await this.userRepo.save(racedUser);
      }
      return {
        user: racedUser,
        householdType: racedUser.household?.type ?? 'family',
        created: false,
      };
    }
  }

  async joinHousehold(
    firebaseUid: string,
    displayName: string,
    householdId: string,
  ): Promise<User> {
    const existing = await this.userRepo.findOne({ where: { firebaseUid } });
    if (existing) {
      if (!existing.displayName || existing.displayName === 'Family member') {
        existing.displayName = displayName;
        await this.userRepo.save(existing);
      }
      return existing;
    }

    const user = this.userRepo.create({
      firebaseUid,
      householdId,
      role: 'member',
      displayName,
    });
    await this.userRepo.save(user);

    await getAuth().setCustomUserClaims(firebaseUid, { household_id: householdId });

    return user;
  }
}
