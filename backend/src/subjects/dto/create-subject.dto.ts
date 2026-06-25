import { IsIn, IsISO8601, IsOptional, IsString, MinLength } from 'class-validator';

export class CreateSubjectDto {
  @IsString()
  @MinLength(1)
  name: string;

  @IsISO8601()
  @IsOptional()
  dob?: string;

  @IsIn(['M', 'F', 'Other'])
  @IsOptional()
  sex?: string;

  @IsIn(['self', 'spouse', 'child', 'parent', 'other'])
  @IsOptional()
  relation?: string;

  @IsString()
  @IsOptional()
  avatarUrl?: string;
}
