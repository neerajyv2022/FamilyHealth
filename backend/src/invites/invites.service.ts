import {
  BadRequestException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { HouseholdInvite } from './entities/household-invite.entity';
import { User } from '../auth/entities/user.entity';
import { Household } from '../auth/entities/household.entity';
import { AuthService } from '../auth/auth.service';
import * as crypto from 'crypto';

@Injectable()
export class InvitesService {
  constructor(
    @InjectRepository(HouseholdInvite)
    private readonly inviteRepo: Repository<HouseholdInvite>,
    @InjectRepository(User)
    private readonly userRepo: Repository<User>,
    @InjectRepository(Household)
    private readonly householdRepo: Repository<Household>,
    private readonly authService: AuthService,
  ) {}

  async createInvite(
    inviterUserId: string,
    inviteeName?: string,
  ): Promise<{ token: string; expiresAt: Date }> {
    const inviter = await this.userRepo.findOne({ where: { id: inviterUserId } });
    if (!inviter) throw new NotFoundException('User not found');

    const token = crypto.randomBytes(12).toString('hex');
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);

    const invite = this.inviteRepo.create({
      householdId: inviter.householdId,
      invitedBy: inviterUserId,
      token,
      inviteeName: inviteeName ?? null,
      expiresAt,
    });
    await this.inviteRepo.save(invite);

    return { token, expiresAt };
  }

  async validateInvite(token: string): Promise<{
    householdName: string;
    inviterName: string;
    expiresAt: Date;
  }> {
    const invite = await this.inviteRepo.findOne({
      where: { token },
      relations: { household: true, inviter: true },
    });

    if (!invite) throw new NotFoundException('Invite not found');
    if (invite.acceptedAt) throw new BadRequestException('Invite already used');
    if (invite.expiresAt < new Date()) throw new BadRequestException('Invite expired');

    return {
      householdName: invite.household.name,
      inviterName: invite.inviter.displayName,
      expiresAt: invite.expiresAt,
    };
  }

  async acceptInvite(
    token: string,
    firebaseUid: string,
    displayName: string,
  ): Promise<{ userId: string; householdId: string; householdType: string }> {
    const invite = await this.inviteRepo.findOne({
      where: { token },
      relations: { household: true },
    });

    if (!invite) throw new NotFoundException('Invite not found');
    if (invite.acceptedAt) throw new BadRequestException('Invite already used');
    if (invite.expiresAt < new Date()) throw new BadRequestException('Invite expired');

    const user = await this.authService.joinHousehold(
      firebaseUid,
      displayName,
      invite.householdId,
    );

    invite.acceptedAt = new Date();
    invite.acceptedBy = user.id;
    await this.inviteRepo.save(invite);

    // Upgrade household type to family when someone joins
    if (invite.household.type === 'individual') {
      await this.householdRepo.update(invite.householdId, { type: 'family' });
    }

    return {
      userId: user.id,
      householdId: invite.householdId,
      householdType: invite.household.type === 'individual' ? 'family' : invite.household.type,
    };
  }
}
