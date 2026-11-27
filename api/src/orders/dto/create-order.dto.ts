import { Transform, Type } from 'class-transformer';
import {
  ArrayMinSize,
  IsArray,
  IsInt,
  IsNotEmpty,
  IsOptional,
  IsString,
  Matches,
  Min,
  ValidateNested,
} from 'class-validator';

export class CreateOrderItemDto {
  @Type(() => Number)
  @IsInt()
  @Min(1)
  productId: number;

  @Type(() => Number)
  @IsInt()
  @Min(1)
  quantity: number;
}

export class CreateOrderDto {
  @IsOptional()
  userId?: unknown;

  @Transform(({ value }) => (typeof value === 'string' ? value.trim() : value))
  @IsString()
  @IsNotEmpty({ message: 'Please enter the cardholder name.' })
  cardName: string;

  @Transform(({ value }) =>
    typeof value === 'string' ? value.replace(/[\s-]+/g, '') : value,
  )
  @Matches(/^\d{13,19}$/, {
    message: 'Please enter a valid card number (13-19 digits).',
  })
  @IsString()
  @IsNotEmpty({ message: 'Please enter the card number.' })
  cardNumber: string;

  @Transform(({ value }) => (typeof value === 'string' ? value.trim() : value))
  @Matches(/^(0[1-9]|1[0-2])\/\d{2}$/, {
    message: 'Expiration date must be in MM/YY format (e.g. 12/28).',
  })
  @IsString()
  @IsNotEmpty({ message: 'Expiration date is required.' })
  cardExpiry: string;

  @Transform(({ value }) => (typeof value === 'string' ? value.trim() : value))
  @Matches(/^\d{3}$/, {
    message: 'CVV must be exactly 3 digits.',
  })
  @IsString()
  @IsNotEmpty({ message: 'CVV is required.' })
  cardCvv: string;

  @IsArray()
  @ArrayMinSize(1, { message: 'Your cart is empty.' })
  @ValidateNested({ each: true })
  @Type(() => CreateOrderItemDto)
  items: CreateOrderItemDto[];
}
