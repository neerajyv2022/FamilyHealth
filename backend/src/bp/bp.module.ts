import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { BpController } from './bp.controller';
import { BpService } from './bp.service';
import { BpReading } from './entities/bp-reading.entity';
import { AuthModule } from '../auth/auth.module';
import { SubjectsModule } from '../subjects/subjects.module';

@Module({
  imports: [TypeOrmModule.forFeature([BpReading]), AuthModule, SubjectsModule],
  controllers: [BpController],
  providers: [BpService],
})
export class BpModule {}
