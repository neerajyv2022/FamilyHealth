import {
  Body,
  Controller,
  Get,
  Param,
  ParseUUIDPipe,
  Post,
  Query,
  UseGuards,
} from '@nestjs/common';
import { GlucoseService } from './glucose.service';
import { CreateGlucoseReadingDto } from './dto/create-glucose-reading.dto';
import { FirebaseAuthGuard } from '../common/guards/firebase-auth.guard';
import {
  CurrentUser,
  HouseholdId,
} from '../common/decorators/current-user.decorator';
import { User } from '../auth/entities/user.entity';

@Controller('glucose')
@UseGuards(FirebaseAuthGuard)
export class GlucoseController {
  constructor(private readonly service: GlucoseService) {}

  @Post()
  create(
    @HouseholdId() householdId: string,
    @CurrentUser() user: User,
    @Body() dto: CreateGlucoseReadingDto,
  ) {
    return this.service.create(householdId, user.id, dto);
  }

  @Get(':subjectId')
  findForSubject(
    @Param('subjectId', ParseUUIDPipe) subjectId: string,
    @HouseholdId() householdId: string,
    @Query('limit') limit?: string,
  ) {
    return this.service.findForSubject(
      subjectId,
      householdId,
      limit ? parseInt(limit, 10) : 50,
    );
  }
}
