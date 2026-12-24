import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import {
  fetchSubjects, createSubject, deleteSubject,
  fetchAllTests, createTest, deleteTest
} from '../store/slices/adminSlice';

export default function AdminDashboard() {
  const dispatch = useDispatch();
  const { subjects, tests } = useSelector((state) => state.admin);
  const [subjectName, setSubjectName] = useState('');
  const [testForm, setTestForm] = useState({
    subjectId: '', name: '', passScore: 5, startTime: '', endTime: '', duration: 30
  });

  useEffect(() => {
    dispatch(fetchSubjects());
    dispatch(fetchAllTests());
  }, [dispatch]);

  const handleAddSubject = (e) => {
    e.preventDefault();
    if (!subjectName.trim()) return;
    dispatch(createSubject({ name: subjectName.trim() }));
    setSubjectName('');
  };

  const handleAddTest = (e) => {
    e.preventDefault();
    dispatch(createTest({
      ...testForm,
      subjectId: Number(testForm.subjectId),
      passScore: Number(testForm.passScore),
      duration: Number(testForm.duration),
    }));
    setTestForm({ subjectId: '', name: '', passScore: 5, startTime: '', endTime: '', duration: 30 });
  };

  return (
    <>
      <div className="card">
        <h2>Управление предметами</h2>
        <form onSubmit={handleAddSubject} className="flex-row" style={{ marginBottom: 14 }}>
          <input style={{ maxWidth: 320 }} placeholder="Название предмета" value={subjectName} onChange={(e) => setSubjectName(e.target.value)} required />
          <button className="btn" type="submit">Добавить предмет</button>
        </form>
        <div className="flex-row">
          {subjects.map((s) => (
            <span key={s.id} className="badge" style={{ background: '#e2e8f0', padding: '6px 12px' }}>
              {s.name}{' '}
              <button style={{ border: 'none', background: 'none', color: '#dc2626', cursor: 'pointer', fontWeight: 'bold' }} onClick={() => dispatch(deleteSubject(s.id))}>×</button>
            </span>
          ))}
        </div>
      </div>

      <div className="card">
        <h2>Создать новый тест</h2>
        <form onSubmit={handleAddTest}>
          <div className="flex-row">
            <div className="form-group" style={{ flex: 1 }}>
              <label>Предмет</label>
              <select required value={testForm.subjectId} onChange={(e) => setTestForm({ ...testForm, subjectId: e.target.value })}>
                <option value="">Выберите предмет...</option>
                {subjects.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select>
            </div>
            <div className="form-group" style={{ flex: 2 }}>
              <label>Название теста</label>
              <input required value={testForm.name} onChange={(e) => setTestForm({ ...testForm, name: e.target.value })} />
            </div>
          </div>
          <div className="flex-row">
            <div className="form-group" style={{ flex: 1 }}>
              <label>Проходной балл</label>
              <input type="number" min={0} required value={testForm.passScore} onChange={(e) => setTestForm({ ...testForm, passScore: e.target.value })} />
            </div>
            <div className="form-group" style={{ flex: 1 }}>
              <label>Длительность (мин.)</label>
              <input type="number" min={1} required value={testForm.duration} onChange={(e) => setTestForm({ ...testForm, duration: e.target.value })} />
            </div>
            <div className="form-group" style={{ flex: 1 }}>
              <label>Начало доступа</label>
              <input type="datetime-local" required value={testForm.startTime} onChange={(e) => setTestForm({ ...testForm, startTime: e.target.value })} />
            </div>
            <div className="form-group" style={{ flex: 1 }}>
              <label>Окончание доступа</label>
              <input type="datetime-local" required value={testForm.endTime} onChange={(e) => setTestForm({ ...testForm, endTime: e.target.value })} />
            </div>
          </div>
          <button className="btn" type="submit">Создать тест</button>
        </form>
      </div>

      <div className="card">
        <h2>Список всех тестов</h2>
        <table className="table">
          <thead>
            <tr>
              <th>Название</th>
              <th>Ключ доступа</th>
              <th>Проходной балл</th>
              <th>Длительность</th>
              <th>Действия</th>
            </tr>
          </thead>
          <tbody>
            {tests.map((t) => (
              <tr key={t.id}>
                <td>{t.name}</td>
                <td><code>{t.accessKey}</code></td>
                <td>{t.passScore}</td>
                <td>{t.duration} мин.</td>
                <td className="flex-row">
                  <Link className="btn btn-sm" to={`/admin/tests/${t.id}`}>Вопросы и статистика</Link>
                  <button className="btn btn-danger btn-sm" onClick={() => dispatch(deleteTest(t.id))}>Удалить</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
