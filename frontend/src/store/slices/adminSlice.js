import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axiosClient from '../../api/axiosClient';

export const fetchSubjects = createAsyncThunk('admin/fetchSubjects', async () => (await axiosClient.get('/subjects')).data);
export const createSubject = createAsyncThunk('admin/createSubject', async (payload) => (await axiosClient.post('/subjects', payload)).data);
export const updateSubject = createAsyncThunk('admin/updateSubject', async ({ id, payload }) => (await axiosClient.put(`/subjects/${id}`, payload)).data);
export const deleteSubject = createAsyncThunk('admin/deleteSubject', async (id) => { await axiosClient.delete(`/subjects/${id}`); return id; });

export const fetchAllTests = createAsyncThunk('admin/fetchAllTests', async () => (await axiosClient.get('/tests')).data);
export const createTest = createAsyncThunk('admin/createTest', async (payload) => (await axiosClient.post('/tests', payload)).data);
export const updateTest = createAsyncThunk('admin/updateTest', async ({ id, payload }) => (await axiosClient.put(`/tests/${id}`, payload)).data);
export const deleteTest = createAsyncThunk('admin/deleteTest', async (id) => { await axiosClient.delete(`/tests/${id}`); return id; });

export const fetchTestQuestions = createAsyncThunk('admin/fetchTestQuestions', async (testId) => (await axiosClient.get(`/tests/${testId}/questions`)).data);
export const createQuestion = createAsyncThunk('admin/createQuestion', async ({ testId, payload }) => (await axiosClient.post(`/tests/${testId}/questions`, payload)).data);
export const deleteQuestion = createAsyncThunk('admin/deleteQuestion', async (questionId) => { await axiosClient.delete(`/questions/${questionId}`); return questionId; });

export const createAnswer = createAsyncThunk('admin/createAnswer', async ({ questionId, payload }) => ({ questionId, answer: (await axiosClient.post(`/questions/${questionId}/answers`, payload)).data }));
export const deleteAnswer = createAsyncThunk('admin/deleteAnswer', async ({ questionId, answerId }) => { await axiosClient.delete(`/answers/${answerId}`); return { questionId, answerId }; });

export const fetchTestStatistics = createAsyncThunk('admin/fetchStatistics', async (testId) => (await axiosClient.get(`/tests/${testId}/statistics`)).data);

const adminSlice = createSlice({
  name: 'admin',
  initialState: { subjects: [], tests: [], currentQuestions: [], statistics: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchSubjects.fulfilled, (state, action) => { state.subjects = action.payload; })
      .addCase(createSubject.fulfilled, (state, action) => { state.subjects.push(action.payload); })
      .addCase(updateSubject.fulfilled, (state, action) => {
        const idx = state.subjects.findIndex((s) => s.id === action.payload.id);
        if (idx !== -1) state.subjects[idx] = action.payload;
      })
      .addCase(deleteSubject.fulfilled, (state, action) => { state.subjects = state.subjects.filter((s) => s.id !== action.payload); })
      .addCase(fetchAllTests.fulfilled, (state, action) => { state.tests = action.payload; })
      .addCase(createTest.fulfilled, (state, action) => { state.tests.push(action.payload); })
      .addCase(updateTest.fulfilled, (state, action) => {
        const idx = state.tests.findIndex((t) => t.id === action.payload.id);
        if (idx !== -1) state.tests[idx] = action.payload;
      })
      .addCase(deleteTest.fulfilled, (state, action) => { state.tests = state.tests.filter((t) => t.id !== action.payload); })
      .addCase(fetchTestQuestions.fulfilled, (state, action) => { state.currentQuestions = action.payload; })
      .addCase(createQuestion.fulfilled, (state, action) => { state.currentQuestions.push({ ...action.payload, answers: action.payload.answers || [] }); })
      .addCase(deleteQuestion.fulfilled, (state, action) => { state.currentQuestions = state.currentQuestions.filter((q) => q.id !== action.payload); })
      .addCase(createAnswer.fulfilled, (state, action) => {
        const q = state.currentQuestions.find((item) => item.id === action.payload.questionId);
        if (q) q.answers = [...(q.answers || []), action.payload.answer];
      })
      .addCase(deleteAnswer.fulfilled, (state, action) => {
        const q = state.currentQuestions.find((item) => item.id === action.payload.questionId);
        if (q && q.answers) q.answers = q.answers.filter((a) => a.id !== action.payload.answerId);
      })
      .addCase(fetchTestStatistics.fulfilled, (state, action) => { state.statistics = action.payload; });
  },
});

export default adminSlice.reducer;
