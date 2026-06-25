import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { SubjectsController } from './subjects.controller';
import { SubjectsService } from './subjects.service';
import { Subject } from './entities/subject.entity';
import { AuthModule } from '../auth/auth.module';

@Module({
  imports: [TypeOrmModule.forFeature([Subject]), AuthModule],
  controllers: [SubjectsController],
  providers: [SubjectsService],
  exports: [TypeOrmModule],
})
export class SubjectsModule {}
