import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { fetchTestByAccessKey, fetchMyResults } from '../store/slices/testingSlice';

export default function StudentDashboard() {
  const [accessKey, setAccessKey] = useState('');
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { history, loading, error, lastResult } = useSelector((state) => state.testing);

  useEffect(() => {
    dispatch(fetchMyResults());
  }, [dispatch]);

  const handleStartTest = async (e) => {
    e.preventDefault();
    if (!accessKey.trim()) return;
    const res = await dispatch(fetchTestByAccessKey(accessKey.trim()));
    if (!res.error) {
      navigate('/test/run');
    }
  };

  return (
    <>
      {lastResult && (
        <div className="card" style={{ borderLeft: '4px solid #2563eb' }}>
          <h3>Результат последнего теста: {lastResult.testName}</h3>
          <p>Набрано баллов: <strong>{lastResult.score}</strong> — Статус:{' '}
            <span className={`badge ${lastResult.passed ? 'badge-success' : 'badge-fail'}`}>
              {lastResult.passed ? 'СДАНО' : 'НЕ СДАНО'}
            </span>
          </p>
        </div>
      )}

      <div className="card">
        <h2>Пройти тест по ключу доступа</h2>
        {error && <div className="error">{error}</div>}
        <form onSubmit={handleStartTest} className="flex-row">
          <input
            style={{ maxWidth: 280 }}
            placeholder="Введите ключ теста (например, A1B2C3D4)"
            value={accessKey}
            onChange={(e) => setAccessKey(e.target.value)}
            required
          />
          <button className="btn" type="submit" disabled={loading}>
            {loading ? 'Поиск...' : 'Начать тестирование'}
          </button>
        </form>
      </div>

      <div className="card">
        <h2>История моих результатов</h2>
        {history.length === 0 ? (
          <p>Вы ещё не проходили ни одного теста.</p>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Тест</th>
                <th>Баллы</th>
                <th>Статус</th>
                <th>Дата завершения</th>
              </tr>
            </thead>
            <tbody>
              {history.map((r) => (
                <tr key={r.id}>
                  <td>{r.testName}</td>
                  <td><strong>{r.score}</strong></td>
                  <td>
                    <span className={`badge ${r.passed ? 'badge-success' : 'badge-fail'}`}>
                      {r.passed ? 'Сдано' : 'Не сдано'}
                    </span>
                  </td>
                  <td>{new Date(r.completedAt).toLocaleString('ru-RU')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}
