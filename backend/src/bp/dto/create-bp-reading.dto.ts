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

export class CreateBpReadingDto {
  @IsUUID()
  subjectId: string;

  @IsISO8601()
  ts: string;

  @IsNumber()
  @Min(60)
  @Max(250)
  systolic: number;

  @IsNumber()
  @Min(40)
  @Max(150)
  diastolic: number;

  @IsNumber()
  @Min(30)
  @Max(250)
  @IsOptional()
  pulse?: number;

  @IsIn(['left', 'right'])
  @IsOptional()
  arm?: string;

  @IsIn(['sitting', 'standing', 'lying'])
  @IsOptional()
  position?: string;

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
