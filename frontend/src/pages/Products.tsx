import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import { useAppDispatch, useAppSelector } from '../hooks/useRedux';
import { fetchProducts, createProduct, updateProduct, deleteProduct } from '../store/productSlice';
import { fetchRawMaterials } from '../store/rawMaterialSlice';
import { Product, ProductRawMaterial } from '../types';
import { productRawMaterialApi } from '../services/api';

const emptyProduct: Product = { code: '', name: '', value: 0 };

const Products: React.FC = () => {
  const dispatch = useAppDispatch();
  const { items: products, loading } = useAppSelector((state) => state.products);
  const { items: rawMaterials } = useAppSelector((state) => state.rawMaterials);

  const [formData, setFormData] = useState<Product>(emptyProduct);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [showForm, setShowForm] = useState(false);

  // Raw material association state
  const [selectedProductId, setSelectedProductId] = useState<number | null>(null);
  const [productMaterials, setProductMaterials] = useState<ProductRawMaterial[]>([]);
  const [materialForm, setMaterialForm] = useState({ rawMaterialId: 0, requiredQuantity: 0 });
  const [loadingMaterials, setLoadingMaterials] = useState(false);

  useEffect(() => {
    dispatch(fetchProducts());
    dispatch(fetchRawMaterials());
  }, [dispatch]);

  // --- Product CRUD ---
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingId) {
        await dispatch(updateProduct({ id: editingId, data: formData })).unwrap();
        toast.success('Product updated successfully');
      } else {
        await dispatch(createProduct(formData)).unwrap();
        toast.success('Product created successfully');
      }
      resetForm();
    } catch (err: any) {
      toast.error(err.message || 'Operation failed');
    }
  };

  const handleEdit = (product: Product) => {
    setFormData({ code: product.code, name: product.name, value: product.value });
    setEditingId(product.id!);
    setShowForm(true);
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this product?')) {
      try {
        await dispatch(deleteProduct(id)).unwrap();
        toast.success('Product deleted successfully');
        if (selectedProductId === id) {
          setSelectedProductId(null);
          setProductMaterials([]);
        }
      } catch (err: any) {
        toast.error(err.message || 'Failed to delete product');
      }
    }
  };

  const resetForm = () => {
    setFormData(emptyProduct);
    setEditingId(null);
    setShowForm(false);
  };

  // --- Raw Material Association ---
  const loadProductMaterials = async (productId: number) => {
    setSelectedProductId(productId);
    setLoadingMaterials(true);
    try {
      const response = await productRawMaterialApi.getByProductId(productId);
      setProductMaterials(response.data);
    } catch {
      toast.error('Failed to load raw materials for product');
    } finally {
      setLoadingMaterials(false);
    }
  };

  const handleAddMaterial = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedProductId || !materialForm.rawMaterialId || materialForm.requiredQuantity <= 0) {
      toast.error('Please select a raw material and enter a valid quantity');
      return;
    }
    try {
      await productRawMaterialApi.add(selectedProductId, {
        rawMaterialId: materialForm.rawMaterialId,
        requiredQuantity: materialForm.requiredQuantity,
      });
      toast.success('Raw material added to product');
      setMaterialForm({ rawMaterialId: 0, requiredQuantity: 0 });
      loadProductMaterials(selectedProductId);
    } catch (err: any) {
      const message = err.response?.data?.message || 'Failed to add raw material';
      toast.error(message);
    }
  };

  const handleRemoveMaterial = async (prmId: number) => {
    if (!selectedProductId) return;
    try {
      await productRawMaterialApi.remove(selectedProductId, prmId);
      toast.success('Raw material removed from product');
      loadProductMaterials(selectedProductId);
    } catch {
      toast.error('Failed to remove raw material');
    }
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'BRL' }).format(value);
  };

  return (
    <div className="page">
      <div className="page-header">
        <h2>Products</h2>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ New Product'}
        </button>
      </div>

      {/* Product Form */}
      {showForm && (
        <div className="card form-card">
          <h3>{editingId ? 'Edit Product' : 'New Product'}</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="code">Code</label>
                <input
                  id="code"
                  type="text"
                  value={formData.code}
                  onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                  placeholder="Product code"
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="name">Name</label>
                <input
                  id="name"
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="Product name"
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="value">Value (R$)</label>
                <input
                  id="value"
                  type="number"
                  step="0.01"
                  min="0.01"
                  value={formData.value || ''}
                  onChange={(e) => setFormData({ ...formData, value: parseFloat(e.target.value) || 0 })}
                  placeholder="0.00"
                  required
                />
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn-primary">
                {editingId ? 'Update' : 'Create'}
              </button>
              {editingId && (
                <button type="button" className="btn btn-secondary" onClick={resetForm}>
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>
      )}

      {/* Products Table */}
      {loading ? (
        <div className="loading">Loading products...</div>
      ) : (
        <div className="card">
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Name</th>
                  <th>Value</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {products.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="text-center">No products registered</td>
                  </tr>
                ) : (
                  products.map((product) => (
                    <tr key={product.id} className={selectedProductId === product.id ? 'row-selected' : ''}>
                      <td>{product.code}</td>
                      <td>{product.name}</td>
                      <td>{formatCurrency(product.value)}</td>
                      <td>
                        <div className="action-buttons">
                          <button
                            className="btn btn-sm btn-info"
                            onClick={() => loadProductMaterials(product.id!)}
                            title="Manage raw materials"
                          >
                            Materials
                          </button>
                          <button
                            className="btn btn-sm btn-warning"
                            onClick={() => handleEdit(product)}
                          >
                            Edit
                          </button>
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDelete(product.id!)}
                          >
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Raw Material Association Panel (RF007) */}
      {selectedProductId && (
        <div className="card mt-4">
          <h3>
            Raw Materials — {products.find((p) => p.id === selectedProductId)?.name}
            <button
              className="btn btn-sm btn-secondary ml-2"
              onClick={() => { setSelectedProductId(null); setProductMaterials([]); }}
            >
              Close
            </button>
          </h3>

          {/* Add Material Form */}
          <form onSubmit={handleAddMaterial} className="form-row mb-3">
            <div className="form-group">
              <label htmlFor="rawMaterial">Raw Material</label>
              <select
                id="rawMaterial"
                value={materialForm.rawMaterialId}
                onChange={(e) => setMaterialForm({ ...materialForm, rawMaterialId: parseInt(e.target.value) })}
                required
              >
                <option value={0}>Select...</option>
                {rawMaterials.map((rm) => (
                  <option key={rm.id} value={rm.id}>
                    {rm.name} (Stock: {rm.stockQuantity})
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label htmlFor="reqQty">Required Quantity</label>
              <input
                id="reqQty"
                type="number"
                step="0.0001"
                min="0.0001"
                value={materialForm.requiredQuantity || ''}
                onChange={(e) =>
                  setMaterialForm({ ...materialForm, requiredQuantity: parseFloat(e.target.value) || 0 })
                }
                placeholder="0.0000"
                required
              />
            </div>
            <div className="form-group form-group-btn">
              <button type="submit" className="btn btn-primary">
                Add
              </button>
            </div>
          </form>

          {/* Associated Materials List */}
          {loadingMaterials ? (
            <div className="loading">Loading...</div>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Raw Material</th>
                    <th>Required Qty</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {productMaterials.length === 0 ? (
                    <tr>
                      <td colSpan={3} className="text-center">
                        No raw materials associated
                      </td>
                    </tr>
                  ) : (
                    productMaterials.map((pm) => (
                      <tr key={pm.id}>
                        <td>{pm.rawMaterialName}</td>
                        <td>{pm.requiredQuantity}</td>
                        <td>
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleRemoveMaterial(pm.id!)}
                          >
                            Remove
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default Products;
