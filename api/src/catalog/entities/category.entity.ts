import { Column, Entity, OneToMany, PrimaryGeneratedColumn } from 'typeorm';
import type { Product } from './product.entity.js';

@Entity('categories')
export class Category {
  @PrimaryGeneratedColumn()
  id: number;

  @Column({ length: 100 })
  name: string;

  @OneToMany('Product', (product: Product) => product.category)
  products: Product[];
}
