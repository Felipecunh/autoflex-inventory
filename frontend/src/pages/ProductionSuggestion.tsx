import React, { useEffect } from 'react';
import { useAppDispatch, useAppSelector } from '../hooks/useRedux';
import { fetchProductionSuggestion } from '../store/productionSlice';

const ProductionSuggestion: React.FC = () => {
  const dispatch = useAppDispatch();
  const { suggestion, loading, error } = useAppSelector((state) => state.production);

  useEffect(() => {
    dispatch(fetchProductionSuggestion());
  }, [dispatch]);

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'BRL' }).format(value);
  };

  const handleRefresh = () => {
    dispatch(fetchProductionSuggestion());
  };

  return (
    <div className="page">
      <div className="page-header">
        <h2>Production Suggestion</h2>
        <button className="btn btn-primary" onClick={handleRefresh} disabled={loading}>
          {loading ? 'Calculating...' : 'Recalculate'}
        </button>
      </div>

      <p className="page-description">
        Products are prioritized by highest value. The system calculates the maximum quantity
        producible with available raw materials in stock.
      </p>

      {loading && <div className="loading">Calculating production suggestion...</div>}

      {error && <div className="error-message">Error: {error}</div>}

      {suggestion && !loading && (
        <>
          {/* Summary Card */}
          <div className="card summary-card">
            <div className="summary-grid">
              <div className="summary-item">
                <span className="summary-label">Products to Produce</span>
                <span className="summary-value">{suggestion.items.length}</span>
              </div>
              <div className="summary-item">
                <span className="summary-label">Total Units</span>
                <span className="summary-value">
                  {suggestion.items.reduce((sum, item) => sum + item.producibleQuantity, 0)}
                </span>
              </div>
              <div className="summary-item highlight">
                <span className="summary-label">Total Estimated Value</span>
                <span className="summary-value">{formatCurrency(suggestion.totalValue)}</span>
              </div>
            </div>
          </div>

          {/* Production Items */}
          {suggestion.items.length === 0 ? (
            <div className="card">
              <div className="empty-state">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
                  <path d="M20.59 13.41l-7.17 7.17a2 2 0 01-2.83 0L2 12V2h10l8.59 8.59a2 2 0 010 2.82z" />
                  <line x1="7" y1="7" x2="7.01" y2="7" />
                </svg>
                <h3>No production possible</h3>
                <p>
                  There are no products that can be produced with the current raw materials in stock.
                  Please check your inventory or product configurations.
                </p>
              </div>
            </div>
          ) : (
            <div className="production-list">
              {suggestion.items.map((item, index) => (
                <div key={item.productId} className="card production-card">
                  <div className="production-header">
                    <div className="production-rank">#{index + 1}</div>
                    <div className="production-info">
                      <h3>{item.productName}</h3>
                      <span className="production-unit-value">
                        Unit value: {formatCurrency(item.productValue)}
                      </span>
                    </div>
                    <div className="production-numbers">
                      <div className="production-qty">
                        <span className="qty-number">{item.producibleQuantity}</span>
                        <span className="qty-label">units</span>
                      </div>
                      <div className="production-subtotal">
                        {formatCurrency(item.subtotal)}
                      </div>
                    </div>
                  </div>

                  {/* Material Usage Details */}
                  <div className="material-usage">
                    <h4>Material Usage</h4>
                    <div className="table-responsive">
                      <table className="table table-sm">
                        <thead>
                          <tr>
                            <th>Raw Material</th>
                            <th>Per Unit</th>
                            <th>Total Needed</th>
                            <th>Stock Before</th>
                            <th>Stock After</th>
                          </tr>
                        </thead>
                        <tbody>
                          {item.materialUsage.map((mu) => (
                            <tr key={mu.rawMaterialId}>
                              <td>{mu.rawMaterialName}</td>
                              <td>{mu.requiredPerUnit}</td>
                              <td>{mu.totalRequired}</td>
                              <td>{mu.stockBefore}</td>
                              <td>
                                <span className={mu.stockAfter === 0 ? 'text-danger' : ''}>
                                  {mu.stockAfter}
                                </span>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default ProductionSuggestion;
