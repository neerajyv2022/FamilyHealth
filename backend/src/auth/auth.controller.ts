import { Body, Controller, Get, HttpCode, NotFoundException, Post, Req, UseGuards } from '@nestjs/common';
import { Throttle, ThrottlerGuard } from '@nestjs/throttler';
import { AuthService } from './auth.service';
import { RegisterDto } from './dto/register.dto';
import { FirebaseTokenGuard } from '../common/guards/firebase-token.guard';

@Controller('auth')
@UseGuards(ThrottlerGuard)
export class AuthController {
  constructor(private readonly authService: AuthService) {}

  @Get('me')
  @UseGuards(FirebaseTokenGuard)
  async me(@Req() req: { firebaseUid: string }) {
    const user = await this.authService.getCurrentUser(req.firebaseUid);
    if (!user) {
      throw new NotFoundException({ code: 'USER_NOT_REGISTERED' });
    }
    return user;
  }

  /**
   * Called once after first Firebase sign-in.
   * Uses FirebaseTokenGuard (JWT-only) so new users who have no DB record can call this.
   * Idempotent — calling again for an existing uid returns the existing user.
   */
  @Post('register')
  @Throttle({ default: { limit: 20, ttl: 60_000 } })
  @UseGuards(FirebaseTokenGuard)
  @HttpCode(200)
  async register(
    @Req() req: { firebaseUid: string },
    @Body() dto: RegisterDto,
  ) {
    const { user, householdType, created } = await this.authService.upsertUser(
      req.firebaseUid,
      dto.householdName,
      dto.displayName,
      dto.mode,
    );
    return {
      userId: user.id,
      householdId: user.householdId,
      householdType,
      role: user.role,
      created,
    };
  }
}
