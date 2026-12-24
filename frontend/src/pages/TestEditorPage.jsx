import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import {
  fetchTestQuestions, createQuestion, deleteQuestion,
  createAnswer, deleteAnswer, fetchTestStatistics
} from '../store/slices/adminSlice';

export default function TestEditorPage() {
  const { testId } = useParams();
  const dispatch = useDispatch();
  const { currentQuestions, statistics } = useSelector((state) => state.admin);

  const [qForm, setQForm] = useState({ text: '', score: 1, type: 'SINGLE_CHOICE' });
  const [answerDrafts, setAnswerDrafts] = useState({});

  useEffect(() => {
    dispatch(fetchTestQuestions(testId));
    dispatch(fetchTestStatistics(testId));
  }, [dispatch, testId]);

  const handleAddQuestion = (e) => {
    e.preventDefault();
    dispatch(createQuestion({ testId, payload: { ...qForm, score: Number(qForm.score) } }));
    setQForm({ text: '', score: 1, type: 'SINGLE_CHOICE' });
  };

  const handleAddAnswer = (e, questionId) => {
    e.preventDefault();
    const draft = answerDrafts[questionId];
    if (!draft?.text?.trim()) return;
    dispatch(createAnswer({
      questionId,
      payload: { text: draft.text.trim(), isCorrect: Boolean(draft.isCorrect) }
    }));
    setAnswerDrafts({ ...answerDrafts, [questionId]: { text: '', isCorrect: false } });
  };

  return (
    <>
      <div style={{ marginBottom: 14 }}>
        <Link to="/" className="btn btn-secondary btn-sm">← Назад к списку тестов</Link>
      </div>

      {statistics && (
        <div className="card">
          <h2>Статистика прохождения теста</h2>
          <div className="flex-row" style={{ gap: 24 }}>
            <div>Всего попыток: <strong>{statistics.totalAttempts}</strong></div>
            <div>Средний балл: <strong>{statistics.averageScore.toFixed(2)}</strong></div>
            <div>Процент сдачи: <strong>{statistics.passRatePercent.toFixed(1)}%</strong></div>
          </div>
        </div>
      )}

      <div className="card">
        <h2>Добавить вопрос</h2>
        <form onSubmit={handleAddQuestion}>
          <div className="form-group">
            <label>Текст вопроса</label>
            <textarea rows={2} required value={qForm.text} onChange={(e) => setQForm({ ...qForm, text: e.target.value })} />
          </div>
          <div className="flex-row">
            <div className="form-group" style={{ flex: 1 }}>
              <label>Тип вопроса</label>
              <select value={qForm.type} onChange={(e) => setQForm({ ...qForm, type: e.target.value })}>
                <option value="SINGLE_CHOICE">Одиночный выбор (SINGLE_CHOICE)</option>
                <option value="MULTIPLE_CHOICE">Множественный выбор (MULTIPLE_CHOICE)</option>
                <option value="TEXT_RESPONSE">Текстовый ответ (TEXT_RESPONSE)</option>
              </select>
            </div>
            <div className="form-group" style={{ width: 140 }}>
              <label>Баллы</label>
              <input type="number" min={1} required value={qForm.score} onChange={(e) => setQForm({ ...qForm, score: e.target.value })} />
            </div>
          </div>
          <button className="btn" type="submit">Добавить вопрос</button>
        </form>
      </div>

      {currentQuestions.map((q, idx) => (
        <div className="card" key={q.id}>
          <div className="flex-row" style={{ justifyContent: 'space-between' }}>
            <h3>{idx + 1}. {q.text} <span className="badge" style={{ background: '#e0e7ff' }}>{q.type} • {q.score} б.</span></h3>
            <button className="btn btn-danger btn-sm" onClick={() => dispatch(deleteQuestion(q.id))}>Удалить вопрос</button>
          </div>

          <ul style={{ listStyle: 'none', margin: '10px 0' }}>
            {q.answers?.map((a) => (
              <li key={a.id} className="flex-row" style={{ justifyContent: 'space-between', padding: '6px 0', borderBottom: '1px solid #f1f5f9' }}>
                <span>
                  {a.text}{' '}
                  {a.isCorrect && <span className="badge badge-success">Верный</span>}
                </span>
                <button className="btn btn-danger btn-sm" onClick={() => dispatch(deleteAnswer({ questionId: q.id, answerId: a.id }))}>Удалить</button>
              </li>
            ))}
          </ul>

          <form onSubmit={(e) => handleAddAnswer(e, q.id)} className="flex-row" style={{ marginTop: 10 }}>
            <input
              style={{ flex: 1 }}
              placeholder={q.type === 'TEXT_RESPONSE' ? 'Эталонный правильный текст ответа...' : 'Текст варианта ответа...'}
              value={answerDrafts[q.id]?.text || ''}
              onChange={(e) => setAnswerDrafts({ ...answerDrafts, [q.id]: { ...answerDrafts[q.id], text: e.target.value } })}
              required
            />
            <label style={{ margin: 0, cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={Boolean(answerDrafts[q.id]?.isCorrect)}
                onChange={(e) => setAnswerDrafts({ ...answerDrafts, [q.id]: { ...answerDrafts[q.id], isCorrect: e.target.checked } })}
              />
              Верный
            </label>
            <button className="btn btn-sm" type="submit">Добавить ответ</button>
          </form>
        </div>
      ))}
    </>
  );
}
