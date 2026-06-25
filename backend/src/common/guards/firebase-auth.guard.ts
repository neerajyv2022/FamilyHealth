import {
  CanActivate,
  ExecutionContext,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import type { DecodedIdToken } from 'firebase-admin/auth';
import { getAuth } from '../../config/firebase.config';
import { User } from '../../auth/entities/user.entity';
import { Household } from '../../auth/entities/household.entity';

@Injectable()
export class FirebaseAuthGuard implements CanActivate {
  constructor(
    @InjectRepository(User) private readonly userRepo: Repository<User>,
    @InjectRepository(Household)
    private readonly householdRepo: Repository<Household>,
  ) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest<{
      headers: Record<string, string>;
      user: User;
      householdId: string;
    }>();

    const authHeader = request.headers['authorization'];
    if (!authHeader?.startsWith('Bearer ')) {
      throw new UnauthorizedException('Missing Bearer token');
    }

    const idToken = authHeader.slice(7);

    let decoded: DecodedIdToken;
    try {
      decoded = await getAuth().verifyIdToken(idToken, true);
    } catch {
      throw new UnauthorizedException('Invalid or expired Firebase token');
    }

    const user = await this.userRepo.findOne({
      where: { firebaseUid: decoded.uid },
    });

    if (!user) {
      throw new UnauthorizedException(
        'User not registered. Call POST /auth/register first.',
      );
    }

    request.user = user;
    request.householdId = user.householdId;
    return true;
  }
}
