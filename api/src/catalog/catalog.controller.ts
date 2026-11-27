import { Controller, Get, Param, ParseIntPipe, Query } from '@nestjs/common';
import { CatalogService } from './catalog.service.js';

@Controller()
export class CatalogController {
  constructor(private readonly catalogService: CatalogService) {}

  @Get('categories')
  getCategories() {
    return this.catalogService.findAllCategories();
  }

  @Get('categories/:id')
  getCategoryById(@Param('id', ParseIntPipe) id: number) {
    return this.catalogService.findCategoryById(id);
  }

  @Get('products')
  getProducts(
    @Query('category_id', new ParseIntPipe({ optional: true }))
    categoryId?: number,
  ) {
    return this.catalogService.findProducts(categoryId);
  }

  @Get('products/:id')
  getProductById(@Param('id', ParseIntPipe) id: number) {
    return this.catalogService.findProductById(id);
  }
}
