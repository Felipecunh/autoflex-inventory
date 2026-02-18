import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import { useAppDispatch, useAppSelector } from '../hooks/useRedux';
import {
  fetchRawMaterials,
  createRawMaterial,
  updateRawMaterial,
  deleteRawMaterial,
} from '../store/rawMaterialSlice';
import { RawMaterial } from '../types';

const emptyMaterial: RawMaterial = { code: '', name: '', stockQuantity: 0 };

const RawMaterials: React.FC = () => {
  const dispatch = useAppDispatch();
  const { items: rawMaterials, loading } = useAppSelector((state) => state.rawMaterials);

  const [formData, setFormData] = useState<RawMaterial>(emptyMaterial);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [showForm, setShowForm] = useState(false);

  useEffect(() => {
    dispatch(fetchRawMaterials());
  }, [dispatch]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingId) {
        await dispatch(updateRawMaterial({ id: editingId, data: formData })).unwrap();
        toast.success('Raw material updated successfully');
      } else {
        await dispatch(createRawMaterial(formData)).unwrap();
        toast.success('Raw material created successfully');
      }
      resetForm();
    } catch (err: any) {
      toast.error(err.message || 'Operation failed');
    }
  };

  const handleEdit = (material: RawMaterial) => {
    setFormData({ code: material.code, name: material.name, stockQuantity: material.stockQuantity });
    setEditingId(material.id!);
    setShowForm(true);
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this raw material?')) {
      try {
        await dispatch(deleteRawMaterial(id)).unwrap();
        toast.success('Raw material deleted successfully');
      } catch (err: any) {
        toast.error(err.message || 'Failed to delete raw material');
      }
    }
  };

  const resetForm = () => {
    setFormData(emptyMaterial);
    setEditingId(null);
    setShowForm(false);
  };

  return (
    <div className="page">
      <div className="page-header">
        <h2>Raw Materials</h2>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ New Material'}
        </button>
      </div>

      {showForm && (
        <div className="card form-card">
          <h3>{editingId ? 'Edit Raw Material' : 'New Raw Material'}</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="code">Code</label>
                <input
                  id="code"
                  type="text"
                  value={formData.code}
                  onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                  placeholder="Material code"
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
                  placeholder="Material name"
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="stockQuantity">Stock Quantity</label>
                <input
                  id="stockQuantity"
                  type="number"
                  step="0.0001"
                  min="0"
                  value={formData.stockQuantity || ''}
                  onChange={(e) =>
                    setFormData({ ...formData, stockQuantity: parseFloat(e.target.value) || 0 })
                  }
                  placeholder="0.0000"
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

      {loading ? (
        <div className="loading">Loading raw materials...</div>
      ) : (
        <div className="card">
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th>
                  <th>Name</th>
                  <th>Stock Quantity</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {rawMaterials.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="text-center">
                      No raw materials registered
                    </td>
                  </tr>
                ) : (
                  rawMaterials.map((rm) => (
                    <tr key={rm.id}>
                      <td>{rm.code}</td>
                      <td>{rm.name}</td>
                      <td>{rm.stockQuantity}</td>
                      <td>
                        <div className="action-buttons">
                          <button className="btn btn-sm btn-warning" onClick={() => handleEdit(rm)}>
                            Edit
                          </button>
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDelete(rm.id!)}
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
    </div>
  );
};

export default RawMaterials;
