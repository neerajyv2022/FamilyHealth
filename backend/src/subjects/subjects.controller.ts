import {
  Body,
  Controller,
  Delete,
  Get,
  HttpCode,
  Param,
  ParseUUIDPipe,
  Patch,
  Post,
  UseGuards,
} from '@nestjs/common';
import { SubjectsService } from './subjects.service';
import { CreateSubjectDto } from './dto/create-subject.dto';
import { UpdateSubjectDto } from './dto/update-subject.dto';
import { FirebaseAuthGuard } from '../common/guards/firebase-auth.guard';
import { HouseholdId } from '../common/decorators/current-user.decorator';

@Controller('subjects')
@UseGuards(FirebaseAuthGuard)
export class SubjectsController {
  constructor(private readonly service: SubjectsService) {}

  @Get()
  findAll(@HouseholdId() householdId: string) {
    return this.service.findAll(householdId);
  }

  @Get(':id')
  findOne(
    @Param('id', ParseUUIDPipe) id: string,
    @HouseholdId() householdId: string,
  ) {
    return this.service.findOne(id, householdId);
  }

  @Post()
  create(
    @HouseholdId() householdId: string,
    @Body() dto: CreateSubjectDto,
  ) {
    return this.service.create(householdId, dto);
  }

  @Patch(':id')
  update(
    @Param('id', ParseUUIDPipe) id: string,
    @HouseholdId() householdId: string,
    @Body() dto: UpdateSubjectDto,
  ) {
    return this.service.update(id, householdId, dto);
  }

  @Delete(':id')
  @HttpCode(204)
  archive(
    @Param('id', ParseUUIDPipe) id: string,
    @HouseholdId() householdId: string,
  ) {
    return this.service.archive(id, householdId);
  }
}
