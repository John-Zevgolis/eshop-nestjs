import { Module } from '@nestjs/common';
import { ConfigModule, ConfigService } from '@nestjs/config';
import { TypeOrmModule } from '@nestjs/typeorm';
import { CatalogModule } from './catalog/catalog.module.js';
import { AuthModule } from './auth/auth.module.js';
import { OrdersModule } from './orders/orders.module.js';

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      envFilePath: ['.env', '../.env'],
    }),
    TypeOrmModule.forRootAsync({
      inject: [ConfigService],
      useFactory: (config: ConfigService) => {
        const rawUrl = config.get<string>('DB_URL') ?? '';
        if (!rawUrl) {
          throw new Error('Missing DB_URL environment variable');
        }

        const parsed = new URL(rawUrl);

        return {
          type: 'mysql',
          host: parsed.hostname,
          port: Number(parsed.port) || 4000,
          database: parsed.pathname.replace(/^\//, ''),
          username: config.get<string>('DB_USER'),
          password: config.get<string>('DB_PASSWORD'),
          ssl: {
            minVersion: 'TLSv1.2',
            rejectUnauthorized: true,
          },
          autoLoadEntities: true,
          synchronize: false,
        };
      },
    }),
    CatalogModule,
    AuthModule,
    OrdersModule,
  ],
})
export class AppModule {}
