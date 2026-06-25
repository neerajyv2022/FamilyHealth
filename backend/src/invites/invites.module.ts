import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { InvitesController } from './invites.controller';
import { InvitesService } from './invites.service';
import { HouseholdInvite } from './entities/household-invite.entity';
import { User } from '../auth/entities/user.entity';
import { Household } from '../auth/entities/household.entity';
import { AuthModule } from '../auth/auth.module';

@Module({
  imports: [
    TypeOrmModule.forFeature([HouseholdInvite, User, Household]),
    AuthModule,
  ],
  controllers: [InvitesController],
  providers: [InvitesService],
})
export class InvitesModule {}
