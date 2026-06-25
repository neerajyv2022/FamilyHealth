import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { GlucoseController } from './glucose.controller';
import { GlucoseService } from './glucose.service';
import { GlucoseReading } from './entities/glucose-reading.entity';
import { AuthModule } from '../auth/auth.module';
import { SubjectsModule } from '../subjects/subjects.module';

@Module({
  imports: [
    TypeOrmModule.forFeature([GlucoseReading]),
    AuthModule,
    SubjectsModule,
  ],
  controllers: [GlucoseController],
  providers: [GlucoseService],
})
export class GlucoseModule {}
