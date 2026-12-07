import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Household } from './entities/household.entity';
import { User } from './entities/user.entity';
import { Subject } from '../subjects/entities/subject.entity';
import { getAuth } from '../config/firebase.config';

@Injectable()
export class AuthService {
  constructor(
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

    const household = this.householdRepo.create({ name: householdName, type: mode });
    await this.householdRepo.save(household);

    const user = this.userRepo.create({
      firebaseUid,
      householdId: household.id,
      role: 'owner',
      displayName,
    });
    await this.userRepo.save(user);

    if (mode === 'individual') {
      const self = this.subjectRepo.create({
        householdId: household.id,
        name: displayName,
      });
      await this.subjectRepo.save(self);
    }

    await getAuth().setCustomUserClaims(firebaseUid, {
      household_id: household.id,
    });

    return { user, householdType: mode, created: true };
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
