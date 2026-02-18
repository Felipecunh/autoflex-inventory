import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { ProductionSuggestion } from '../types';
import { productionApi } from '../services/api';

interface ProductionState {
  suggestion: ProductionSuggestion | null;
  loading: boolean;
  error: string | null;
}

const initialState: ProductionState = {
  suggestion: null,
  loading: false,
  error: null,
};

export const fetchProductionSuggestion = createAsyncThunk(
  'production/fetchSuggestion',
  async () => {
    const response = await productionApi.getSuggestion();
    return response.data;
  }
);

const productionSlice = createSlice({
  name: 'production',
  initialState,
  reducers: {
    clearSuggestion: (state) => {
      state.suggestion = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchProductionSuggestion.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchProductionSuggestion.fulfilled, (state, action) => {
        state.loading = false;
        state.suggestion = action.payload;
      })
      .addCase(fetchProductionSuggestion.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch production suggestion';
      });
  },
});

export const { clearSuggestion } = productionSlice.actions;
export default productionSlice.reducer;
