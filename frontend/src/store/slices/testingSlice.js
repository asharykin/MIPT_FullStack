import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axiosClient from '../../api/axiosClient';

export const fetchTestByAccessKey = createAsyncThunk('testing/fetchByKey', async (accessKey, { rejectWithValue }) => {
  try {
    const { data: test } = await axiosClient.get(`/tests/access?key=${encodeURIComponent(accessKey)}`);
    const { data: questions } = await axiosClient.get(`/tests/${test.id}/questions`);
    return { test, questions };
  } catch (err) {
    return rejectWithValue(err.response?.data?.error || 'Тест по указанному ключу не найден');
  }
});

export const submitTestAnswers = createAsyncThunk('testing/submit', async ({ testId, answers }, { rejectWithValue }) => {
  try {
    const { data } = await axiosClient.post(`/tests/${testId}/submit`, { answers });
    return data;
  } catch (err) {
    return rejectWithValue(err.response?.data?.error || 'Не удалось отправить ответы');
  }
});

export const fetchMyResults = createAsyncThunk('testing/fetchMyResults', async (_, { rejectWithValue }) => {
  try {
    const { data } = await axiosClient.get('/results');
    return data;
  } catch (err) {
    return rejectWithValue(err.response?.data?.error || 'Не удалось загрузить историю результатов');
  }
});

const testingSlice = createSlice({
  name: 'testing',
  initialState: { activeTest: null, questions: [], userAnswers: {}, lastResult: null, history: [], loading: false, error: null },
  reducers: {
    setSingleChoice(state, action) {
      const { questionId, answerId } = action.payload;
      state.userAnswers[questionId] = { questionId, selectedAnswerIds: [answerId], textAnswer: null };
    },
    toggleMultipleChoice(state, action) {
      const { questionId, answerId } = action.payload;
      const current = state.userAnswers[questionId]?.selectedAnswerIds || [];
      const updated = current.includes(answerId) ? current.filter((id) => id !== answerId) : [...current, answerId];
      state.userAnswers[questionId] = { questionId, selectedAnswerIds: updated, textAnswer: null };
    },
    setTextAnswer(state, action) {
      const { questionId, textAnswer } = action.payload;
      state.userAnswers[questionId] = { questionId, selectedAnswerIds: [], textAnswer };
    },
    resetActiveTest(state) {
      state.activeTest = null;
      state.questions = [];
      state.userAnswers = {};
      state.lastResult = null;
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchTestByAccessKey.pending, (state) => { state.loading = true; state.error = null; state.lastResult = null; })
      .addCase(fetchTestByAccessKey.fulfilled, (state, action) => {
        state.loading = false;
        state.activeTest = action.payload.test;
        state.questions = action.payload.questions;
        state.userAnswers = {};
      })
      .addCase(fetchTestByAccessKey.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(submitTestAnswers.pending, (state) => { state.loading = true; })
      .addCase(submitTestAnswers.fulfilled, (state, action) => { state.loading = false; state.lastResult = action.payload; state.activeTest = null; })
      .addCase(submitTestAnswers.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(fetchMyResults.fulfilled, (state, action) => { state.history = action.payload; });
  },
});

export const { setSingleChoice, toggleMultipleChoice, setTextAnswer, resetActiveTest } = testingSlice.actions;
export default testingSlice.reducer;
