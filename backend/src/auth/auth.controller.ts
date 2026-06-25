import { Body, Controller, HttpCode, Post, Req, UseGuards } from '@nestjs/common';
import { AuthService } from './auth.service';
import { RegisterDto } from './dto/register.dto';
import { FirebaseAuthGuard } from '../common/guards/firebase-auth.guard';

@Controller('auth')
export class AuthController {
  constructor(private readonly authService: AuthService) {}

  /**
   * Called once after first Firebase sign-in.
   * Idempotent — calling again for an existing uid returns the existing user.
   */
  @Post('register')
  @UseGuards(FirebaseAuthGuard)
  @HttpCode(200)
  async register(
    @Req() req: { user: { firebaseUid: string } },
    @Body() dto: RegisterDto,
  ) {
    const { user, created } = await this.authService.upsertUser(
      req.user.firebaseUid,
      dto.householdName,
    );
    return {
      userId: user.id,
      householdId: user.householdId,
      role: user.role,
      created,
    };
  }
}
