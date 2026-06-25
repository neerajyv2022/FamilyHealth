import {
  Body,
  Controller,
  Get,
  HttpCode,
  Param,
  Post,
  Req,
  UseGuards,
} from '@nestjs/common';
import { InvitesService } from './invites.service';
import { FirebaseAuthGuard } from '../common/guards/firebase-auth.guard';
import { FirebaseTokenGuard } from '../common/guards/firebase-token.guard';

@Controller('invites')
export class InvitesController {
  constructor(private readonly invitesService: InvitesService) {}

  @Post()
  @UseGuards(FirebaseAuthGuard)
  @HttpCode(201)
  async createInvite(
    @Req() req: { user: { id: string } },
    @Body() body: { inviteeName?: string },
  ) {
    return this.invitesService.createInvite(req.user.id, body.inviteeName);
  }

  @Get(':token')
  async validateInvite(@Param('token') token: string) {
    return this.invitesService.validateInvite(token);
  }

  @Post(':token/accept')
  @UseGuards(FirebaseTokenGuard)
  @HttpCode(200)
  async acceptInvite(
    @Param('token') token: string,
    @Req() req: { firebaseUid: string },
    @Body() body: { displayName: string },
  ) {
    return this.invitesService.acceptInvite(token, req.firebaseUid, body.displayName);
  }
}
