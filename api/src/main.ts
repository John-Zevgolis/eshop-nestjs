import { BadRequestException, ValidationPipe } from '@nestjs/common';
import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module.js';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);

  app.setGlobalPrefix('api');

  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      forbidNonWhitelisted: true,
      transform: true,
      stopAtFirstError: true,
      exceptionFactory: (errors) => {
        const fieldErrors: Record<string, string> = {};

        for (const err of errors) {
          if (err.constraints) {
            fieldErrors[err.property] = Object.values(err.constraints)[0];
          } else if (err.children?.[0]?.constraints) {
            fieldErrors[err.property] = Object.values(
              err.children[0].constraints,
            )[0];
          }
        }

        const hasFieldErrors = Object.keys(fieldErrors).length > 0;

        return new BadRequestException({
          status: 'error',
          success: false,
          errors: fieldErrors,
          message:
            fieldErrors.items ?? (hasFieldErrors ? '' : 'Validation failed'),
        });
      },
    }),
  );

  await app.listen(8080);
}
bootstrap();
