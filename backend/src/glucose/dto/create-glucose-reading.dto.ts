import {
  IsIn,
  IsISO8601,
  IsNumber,
  IsOptional,
  IsString,
  IsUUID,
  Max,
  Min,
} from 'class-validator';
import { MEAL_CONTEXTS } from '../entities/glucose-reading.entity';

export class CreateGlucoseReadingDto {
  @IsUUID()
  subjectId: string;

  @IsISO8601()
  ts: string;

  @IsNumber()
  @Min(10)
  @Max(600)
  valueMgdl: number;

  @IsIn(MEAL_CONTEXTS)
  mealContext: string;

  @IsIn(['manual', 'health_connect'])
  @IsOptional()
  source?: string;

  @IsString()
  @IsOptional()
  photoUrl?: string;

  @IsString()
  @IsOptional()
  note?: string;

  @IsUUID()
  @IsOptional()
  syncId?: string;
}
