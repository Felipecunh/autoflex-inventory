import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { RawMaterial } from '../types';
import { rawMaterialApi } from '../services/api';

interface RawMaterialState {
  items: RawMaterial[];
  loading: boolean;
  error: string | null;
}

const initialState: RawMaterialState = {
  items: [],
  loading: false,
  error: null,
};

export const fetchRawMaterials = createAsyncThunk('rawMaterials/fetchAll', async () => {
  const response = await rawMaterialApi.getAll();
  return response.data;
});

export const createRawMaterial = createAsyncThunk(
  'rawMaterials/create',
  async (data: RawMaterial) => {
    const response = await rawMaterialApi.create(data);
    return response.data;
  }
);

export const updateRawMaterial = createAsyncThunk(
  'rawMaterials/update',
  async ({ id, data }: { id: number; data: RawMaterial }) => {
    const response = await rawMaterialApi.update(id, data);
    return response.data;
  }
);

export const deleteRawMaterial = createAsyncThunk('rawMaterials/delete', async (id: number) => {
  await rawMaterialApi.delete(id);
  return id;
});

const rawMaterialSlice = createSlice({
  name: 'rawMaterials',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchRawMaterials.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchRawMaterials.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload;
      })
      .addCase(fetchRawMaterials.rejected, (state, action) => {
        state.loading = false;
        state.error = action.error.message || 'Failed to fetch raw materials';
      })
      .addCase(createRawMaterial.fulfilled, (state, action) => {
        state.items.push(action.payload);
      })
      .addCase(createRawMaterial.rejected, (state, action) => {
        state.error = action.error.message || 'Failed to create raw material';
      })
      .addCase(updateRawMaterial.fulfilled, (state, action) => {
        const index = state.items.findIndex((rm) => rm.id === action.payload.id);
        if (index !== -1) {
          state.items[index] = action.payload;
        }
      })
      .addCase(updateRawMaterial.rejected, (state, action) => {
        state.error = action.error.message || 'Failed to update raw material';
      })
      .addCase(deleteRawMaterial.fulfilled, (state, action) => {
        state.items = state.items.filter((rm) => rm.id !== action.payload);
      })
      .addCase(deleteRawMaterial.rejected, (state, action) => {
        state.error = action.error.message || 'Failed to delete raw material';
      });
  },
});

export const { clearError } = rawMaterialSlice.actions;
export default rawMaterialSlice.reducer;
