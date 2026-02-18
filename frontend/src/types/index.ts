export interface Product {
  id?: number;
  code: string;
  name: string;
  value: number;
  rawMaterials?: ProductRawMaterial[];
}

export interface RawMaterial {
  id?: number;
  code: string;
  name: string;
  stockQuantity: number;
}

export interface ProductRawMaterial {
  id?: number;
  rawMaterialId: number;
  rawMaterialName?: string;
  requiredQuantity: number;
}

export interface ProductionSuggestion {
  items: ProductionItem[];
  totalValue: number;
}

export interface ProductionItem {
  productId: number;
  productName: string;
  productValue: number;
  producibleQuantity: number;
  subtotal: number;
  materialUsage: MaterialUsage[];
}

export interface MaterialUsage {
  rawMaterialId: number;
  rawMaterialName: string;
  requiredPerUnit: number;
  totalRequired: number;
  stockBefore: number;
  stockAfter: number;
}
