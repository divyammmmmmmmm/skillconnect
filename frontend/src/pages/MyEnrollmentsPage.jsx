import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { enrollmentApi } from '../api/client';
import Alert from '../components/Alert';
import { useAuth } from '../context/AuthContext';

export default function MyEnrollmentsPage() {
  const { user } = useAuth();
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!user) return;
    setLoading(true);
    enrollmentApi
      .getByStudent(user.id)
      .then(setEnrollments)
      .catch((err) => setError(err.message || 'Failed to load enrollments'))
      .finally(() => setLoading(false));
  }, [user]);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Enrollments</h1>
          <p className="page-subtitle">Courses you have registered for on SkillConnect.</p>
        </div>
        <Link to="/courses" className="btn btn-primary">
          Browse More Courses
        </Link>
      </div>

      <Alert type="error" message={error} />

      {loading ? (
        <div className="card empty-state">Loading your enrollments...</div>
      ) : enrollments.length === 0 ? (
        <div className="card empty-state">
          <p>You have not enrolled in any courses yet.</p>
          <Link to="/courses" className="btn btn-primary">
            Explore Courses
          </Link>
        </div>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Course</th>
                <th>Category</th>
                <th>Trainer</th>
                <th>Duration</th>
                <th>Enrolled On</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {enrollments.map((item) => (
                <tr key={item.id}>
                  <td>
                    <strong>{item.courseTitle}</strong>
                  </td>
                  <td>{item.courseCategory || '—'}</td>
                  <td>{item.trainer || '—'}</td>
                  <td>{item.duration || '—'}</td>
                  <td>
                    {item.enrollmentDate
                      ? new Date(item.enrollmentDate).toLocaleDateString()
                      : '—'}
                  </td>
                  <td>
                    <span className="status-badge">{item.status}</span>
                  </td>
                  <td>
                    <Link to={`/courses/${item.courseId}`} className="btn btn-secondary btn-sm">
                      View Course
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
