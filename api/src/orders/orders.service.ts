import { BadRequestException, Injectable } from '@nestjs/common';
import { DataSource } from 'typeorm';
import { Product } from '../catalog/entities/product.entity.js';
import { CreateOrderDto } from './dto/create-order.dto.js';
import { OrderItem } from './entities/order-item.entity.js';
import { Order } from './entities/order.entity.js';

const SHIPPING_FEE = 5.0;

@Injectable()
export class OrdersService {
  constructor(private readonly dataSource: DataSource) {}

  async createOrder(userId: number, dto: CreateOrderDto) {
    const orderId = await this.dataSource.transaction(async (manager) => {
      let subtotal = 0;
      const resolvedItems: {
        productId: number;
        quantity: number;
        unitPrice: number;
      }[] = [];

      for (const item of dto.items) {
        if (item.quantity <= 0) {
          continue;
        }

        const product = await manager.findOne(Product, {
          where: { id: item.productId },
        });

        if (!product) {
          continue;
        }

        const unitPrice = Number(product.price);
        subtotal += unitPrice * item.quantity;
        resolvedItems.push({
          productId: product.id,
          quantity: item.quantity,
          unitPrice,
        });
      }

      if (resolvedItems.length === 0) {
        throw new BadRequestException({
          status: 'error',
          message: 'No valid products found in order.',
        });
      }

      const totalAmount = Number((subtotal + SHIPPING_FEE).toFixed(2));

      const orderEntity = manager.create(Order, {
        userId,
        cardHolder: dto.cardName,
        totalAmount,
      });
      const savedOrder = await manager.save(Order, orderEntity);

      const itemEntities = resolvedItems.map((r) =>
        manager.create(OrderItem, {
          orderId: savedOrder.id,
          productId: r.productId,
          quantity: r.quantity,
          unitPrice: r.unitPrice,
        }),
      );
      await manager.save(OrderItem, itemEntities);

      return savedOrder.id;
    });

    return {
      status: 'success',
      orderId,
      message: 'Your order has been placed successfully! Redirecting...',
      redirect: '/',
    };
  }
}
