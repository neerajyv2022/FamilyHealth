import { Module } from '@nestjs/common';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { ConfigModule } from '@nestjs/config';
import { TypeOrmModule } from '@nestjs/typeorm';
import { AuthModule } from './auth/auth.module';
import { SubjectsModule } from './subjects/subjects.module';
import { BpModule } from './bp/bp.module';
import { GlucoseModule } from './glucose/glucose.module';
import { TrendsModule } from './trends/trends.module';
import { InvitesModule } from './invites/invites.module';
import { ThrottlerModule } from '@nestjs/throttler';
import { initFirebase } from './config/firebase.config';
import { AppController } from './app.controller';

initFirebase();

@Module({
  controllers: [AppController],
  providers: [AppService],
  imports: [
    ConfigModule.forRoot({ isGlobal: true }),
    ThrottlerModule.forRoot([{ ttl: 60_000, limit: 10 }]),
    TypeOrmModule.forRoot({
      type: 'postgres',
      url: process.env.DATABASE_URL,
      autoLoadEntities: true,
      synchronize: false,
    }),
    AuthModule,
    SubjectsModule,
    BpModule,
    GlucoseModule,
    TrendsModule,
    InvitesModule,
  ],
  controllers: [AppController],
})
export class AppModule {}
