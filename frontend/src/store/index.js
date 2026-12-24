import { configureStore } from '@reduxjs/toolkit';
import authReducer from './slices/authSlice';
import testingReducer from './slices/testingSlice';
import adminReducer from './slices/adminSlice';

export const store = configureStore({
  reducer: {
    auth: authReducer,
    testing: testingReducer,
    admin: adminReducer,
  },
});
