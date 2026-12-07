import { useEffect, useState } from 'react';
import { courseApi } from '../api/client';
import Alert from '../components/Alert';

const EMPTY_FORM = {
  title: '',
  category: '',
  description: '',
  duration: '',
  trainer: '',
  fee: ''
};

export default function AdminCoursesPage() {
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadCourses = async () => {
    setLoading(true);
    try {
      const data = await courseApi.getAll();
      setCourses(data);
    } catch (err) {
      setError(err.message || 'Failed to load courses');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCourses();
  }, []);

  const validate = () => {
    const errors = {};
    if (!form.title.trim()) errors.title = 'Course title is required';
    if (!form.category.trim()) errors.category = 'Category is required';
    if (!form.description.trim()) errors.description = 'Description is required';
    if (!form.duration.trim()) errors.duration = 'Duration is required';
    if (!form.trainer.trim()) errors.trainer = 'Trainer name is required';
    if (form.fee === '' || Number(form.fee) < 0 || Number.isNaN(Number(form.fee))) {
      errors.fee = 'Fee must be 0 or greater';
    }
    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    if (!validate()) return;

    setSaving(true);
    const payload = {
      title: form.title.trim(),
      category: form.category.trim(),
      description: form.description.trim(),
      duration: form.duration.trim(),
      trainer: form.trainer.trim(),
      fee: Number(form.fee)
    };

    try {
      if (editingId) {
        await courseApi.update(editingId, payload);
        setSuccess('Course updated successfully.');
      } else {
        await courseApi.create(payload);
        setSuccess('Course added successfully.');
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      setFieldErrors({});
      await loadCourses();
    } catch (err) {
      setError(err.message || 'Failed to save course');
      if (err.fieldErrors) setFieldErrors(err.fieldErrors);
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (course) => {
    setEditingId(course.id);
    setForm({
      title: course.title,
      category: course.category,
      description: course.description,
      duration: course.duration,
      trainer: course.trainer,
      fee: String(course.fee)
    });
    setFieldErrors({});
    setError('');
    setSuccess('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleCancelEdit = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setFieldErrors({});
  };

  const handleDelete = async (course) => {
    if (!window.confirm(`Delete "${course.title}"?`)) return;
    setError('');
    setSuccess('');
    try {
      await courseApi.remove(course.id);
      setSuccess(`Deleted "${course.title}".`);
      if (editingId === course.id) handleCancelEdit();
      await loadCourses();
    } catch (err) {
      setError(err.message || 'Failed to delete course');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin Course Management</h1>
          <p className="page-subtitle">Add, update, view, and remove training courses.</p>
        </div>
      </div>

      <Alert type="error" message={error} />
      <Alert type="success" message={success} />

      <div className="card" style={{ marginBottom: '28px' }}>
        <h2 style={{ marginTop: 0 }}>{editingId ? 'Edit Course' : 'Add New Course'}</h2>
        <form className="form-grid" onSubmit={handleSubmit} noValidate>
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
              gap: '16px'
            }}
          >
            <div className="form-group">
              <label htmlFor="course-title">Title</label>
              <input
                id="course-title"
                type="text"
                value={form.title}
                onChange={(e) => handleChange('title', e.target.value)}
                placeholder="Spring Boot Microservices"
              />
              {fieldErrors.title && <span className="field-error">{fieldErrors.title}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="course-category">Category</label>
              <input
                id="course-category"
                type="text"
                value={form.category}
                onChange={(e) => handleChange('category', e.target.value)}
                placeholder="Backend"
              />
              {fieldErrors.category && <span className="field-error">{fieldErrors.category}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="course-trainer">Trainer</label>
              <input
                id="course-trainer"
                type="text"
                value={form.trainer}
                onChange={(e) => handleChange('trainer', e.target.value)}
                placeholder="Priya Nair"
              />
              {fieldErrors.trainer && <span className="field-error">{fieldErrors.trainer}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="course-duration">Duration</label>
              <input
                id="course-duration"
                type="text"
                value={form.duration}
                onChange={(e) => handleChange('duration', e.target.value)}
                placeholder="8 Weeks"
              />
              {fieldErrors.duration && <span className="field-error">{fieldErrors.duration}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="course-fee">Fee (INR)</label>
              <input
                id="course-fee"
                type="number"
                min="0"
                step="0.01"
                value={form.fee}
                onChange={(e) => handleChange('fee', e.target.value)}
                placeholder="4999"
              />
              {fieldErrors.fee && <span className="field-error">{fieldErrors.fee}</span>}
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="course-description">Description</label>
            <textarea
              id="course-description"
              rows="3"
              value={form.description}
              onChange={(e) => handleChange('description', e.target.value)}
              placeholder="Detailed overview of skills and modules covered..."
            />
            {fieldErrors.description && (
              <span className="field-error">{fieldErrors.description}</span>
            )}
          </div>

          <div style={{ display: 'flex', gap: '12px' }}>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : editingId ? 'Update Course' : 'Add Course'}
            </button>
            {editingId && (
              <button type="button" className="btn btn-secondary" onClick={handleCancelEdit}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card table-wrap">
        <h2 style={{ marginTop: 0 }}>All Courses ({courses.length})</h2>
        {loading ? (
          <div className="empty-state">Loading courses...</div>
        ) : courses.length === 0 ? (
          <div className="empty-state">No courses available yet.</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Trainer</th>
                <th>Duration</th>
                <th>Fee</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((course) => (
                <tr key={course.id}>
                  <td>
                    <strong>{course.title}</strong>
                  </td>
                  <td>{course.category}</td>
                  <td>{course.trainer}</td>
                  <td>{course.duration}</td>
                  <td>₹{Number(course.fee).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</td>
                  <td>
                    <div style={{ display: 'flex', gap: '8px' }}>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => handleEdit(course)}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDelete(course)}
                      >
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
