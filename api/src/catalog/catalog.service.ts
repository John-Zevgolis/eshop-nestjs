import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { Category } from './entities/category.entity.js';
import { Product } from './entities/product.entity.js';

@Injectable()
export class CatalogService {
  constructor(
    @InjectRepository(Category)
    private readonly categoryRepo: Repository<Category>,
    @InjectRepository(Product)
    private readonly productRepo: Repository<Product>,
  ) {}

  async findAllCategories(): Promise<Category[]> {
    return this.categoryRepo.find({
      order: { id: 'ASC' },
    });
  }

  async findCategoryById(id: number): Promise<Category> {
    const category = await this.categoryRepo.findOne({ where: { id } });
    if (!category) {
      throw new NotFoundException(`Category with ID ${id} not found`);
    }
    return category;
  }

  async findProducts(categoryId?: number) {
    const products = await this.productRepo.find({
      where: categoryId ? { categoryId } : {},
      relations: { category: true },
      order: { id: 'ASC' },
    });

    return products.map((p) => this.mapProduct(p));
  }

  async findProductById(id: number) {
    const product = await this.productRepo.findOne({
      where: { id },
      relations: { category: true },
    });
    if (!product) {
      throw new NotFoundException(`Product with ID ${id} not found`);
    }
    return this.mapProduct(product);
  }

  private mapProduct(p: Product) {
    return {
      id: p.id,
      title: p.title,
      description: p.description,
      price: p.price,
      image: p.image,
      categoryId: p.categoryId,
      categoryName: p.category?.name ?? null,
    };
  }
}
