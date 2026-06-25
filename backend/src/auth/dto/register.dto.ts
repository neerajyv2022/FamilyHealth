import { IsIn, IsOptional, IsString, MinLength } from 'class-validator';

export class RegisterDto {
  @IsString()
  @MinLength(1)
  householdName: string;

  @IsString()
  @MinLength(1)
  displayName: string;

  @IsString()
  @IsIn(['individual', 'family'])
  @IsOptional()
  mode: 'individual' | 'family' = 'family';
}
