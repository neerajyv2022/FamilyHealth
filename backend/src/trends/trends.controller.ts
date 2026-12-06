import {
  Controller,
  DefaultValuePipe,
  Get,
  Param,
  ParseEnumPipe,
  ParseUUIDPipe,
  Query,
  UseGuards,
} from '@nestjs/common';
import { TrendsService, TrendRange } from './trends.service';
import { FirebaseAuthGuard } from '../common/guards/firebase-auth.guard';
import { HouseholdId } from '../common/decorators/current-user.decorator';

@Controller('trends')
@UseGuards(FirebaseAuthGuard)
export class TrendsController {
  constructor(private readonly service: TrendsService) {}

  @Get('bp/:subjectId')
  getBpTrend(
    @Param('subjectId', ParseUUIDPipe) subjectId: string,
    @HouseholdId() householdId: string,
    @Query('range', new DefaultValuePipe(TrendRange.Month), new ParseEnumPipe(TrendRange))
    range: TrendRange,
  ) {
    return this.service.getBpTrend(subjectId, householdId, range);
  }

  @Get('glucose/:subjectId')
  getGlucoseTrend(
    @Param('subjectId', ParseUUIDPipe) subjectId: string,
    @HouseholdId() householdId: string,
    @Query('range', new DefaultValuePipe(TrendRange.Month), new ParseEnumPipe(TrendRange))
    range: TrendRange,
    @Query('mealContext') mealContext?: string,
  ) {
    return this.service.getGlucoseTrend(subjectId, householdId, range, mealContext);
  }
}
