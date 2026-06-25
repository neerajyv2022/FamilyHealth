import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Household } from './entities/household.entity';
import { User } from './entities/user.entity';
import { getAuth } from '../config/firebase.config';

@Injectable()
export class AuthService {
  constructor(
    @InjectRepository(Household)
    private readonly householdRepo: Repository<Household>,
    @InjectRepository(User)
    private readonly userRepo: Repository<User>,
  ) {}

  async upsertUser(
    firebaseUid: string,
    householdName: string,
  ): Promise<{ user: User; created: boolean }> {
    const existing = await this.userRepo.findOne({
      where: { firebaseUid },
    });

    if (existing) {
      return { user: existing, created: false };
    }

    const household = this.householdRepo.create({ name: householdName });
    await this.householdRepo.save(household);

    const user = this.userRepo.create({
      firebaseUid,
      householdId: household.id,
      role: 'owner',
    });
    await this.userRepo.save(user);

    // Set household_id as a custom claim so Firebase Storage rules can scope by household
    await getAuth().setCustomUserClaims(firebaseUid, {
      household_id: household.id,
    });

    return { user, created: true };
  }
}
