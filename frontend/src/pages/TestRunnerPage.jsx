import React, { useEffect, useState, useCallback } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { setSingleChoice, toggleMultipleChoice, setTextAnswer, submitTestAnswers } from '../store/slices/testingSlice';

export default function TestRunnerPage() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { activeTest, questions, userAnswers, loading, error } = useSelector((state) => state.testing);
  const [secondsLeft, setSecondsLeft] = useState(() => (activeTest ? activeTest.duration * 60 : 0));

  const handleSubmit = useCallback(async () => {
    if (!activeTest) return;
    const answersPayload = questions.map((q) => {
      const saved = userAnswers[q.id];
      return {
        questionId: q.id,
        selectedAnswerIds: saved?.selectedAnswerIds || [],
        textAnswer: saved?.textAnswer || null,
      };
    });
    const res = await dispatch(submitTestAnswers({ testId: activeTest.id, answers: answersPayload }));
    if (!res.error) {
      navigate('/');
    }
  }, [activeTest, questions, userAnswers, dispatch, navigate]);

  useEffect(() => {
    if (!activeTest) {
      navigate('/');
      return;
    }
    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          handleSubmit();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [activeTest, navigate, handleSubmit]);

  if (!activeTest) return null;

  const mins = Math.floor(secondsLeft / 60);
  const secs = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div>
      <div className="card flex-row" style={{ justifyContent: 'space-between' }}>
        <div>
          <h2>{activeTest.name}</h2>
          <p style={{ fontSize: 14, color: '#4b5563' }}>Проходной балл: {activeTest.passScore}</p>
        </div>
        <div className="timer">Осталось: {mins}:{secs}</div>
      </div>

      {error && <div className="error">{error}</div>}

      {questions.map((q, idx) => (
        <div className="card" key={q.id}>
          <h3>{idx + 1}. {q.text} <span style={{ fontSize: 13, color: '#6b7280' }}>({q.score} б.)</span></h3>

          {q.type === 'SINGLE_CHOICE' && q.answers?.map((a) => (
            <label key={a.id} style={{ cursor: 'pointer', marginBottom: 8 }}>
              <input
                type="radio"
                name={`q_${q.id}`}
                checked={userAnswers[q.id]?.selectedAnswerIds?.[0] === a.id}
                onChange={() => dispatch(setSingleChoice({ questionId: q.id, answerId: a.id }))}
              />
              {a.text}
            </label>
          ))}

          {q.type === 'MULTIPLE_CHOICE' && q.answers?.map((a) => (
            <label key={a.id} style={{ cursor: 'pointer', marginBottom: 8 }}>
              <input
                type="checkbox"
                checked={(userAnswers[q.id]?.selectedAnswerIds || []).includes(a.id)}
                onChange={() => dispatch(toggleMultipleChoice({ questionId: q.id, answerId: a.id }))}
              />
              {a.text}
            </label>
          ))}

          {q.type === 'TEXT_RESPONSE' && (
            <input
              placeholder="Введите ваш ответ..."
              value={userAnswers[q.id]?.textAnswer || ''}
              onChange={(e) => dispatch(setTextAnswer({ questionId: q.id, textAnswer: e.target.value }))}
            />
          )}
        </div>
      ))}

      <button className="btn" onClick={handleSubmit} disabled={loading}>
        {loading ? 'Отправка...' : 'Завершить и отправить ответы'}
      </button>
    </div>
  );
}
