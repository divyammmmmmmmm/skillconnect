import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { courseApi, enrollmentApi } from '../api/client';
import Alert from '../components/Alert';
import { useAuth } from '../context/AuthContext';

export default function CourseDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [course, setCourse] = useState(null);
  const [alreadyEnrolled, setAlreadyEnrolled] = useState(false);
  const [loading, setLoading] = useState(true);
  const [enrolling, setEnrolling] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');

    courseApi
      .getById(id)
      .then(async (courseData) => {
        if (!active) return;
        setCourse(courseData);
        if (user) {
          try {
            const checkRes = await enrollmentApi.check(user.id, courseData.id);
            if (active) setAlreadyEnrolled(Boolean(checkRes?.enrolled));
          } catch {
            // Ignore check failure; backend still guards duplicate enrollments
          }
        }
      })
      .catch((err) => {
        if (active) setError(err.message || 'Course not found');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [id, user]);

  const handleEnroll = async () => {
    if (!user) {
      navigate('/login', { state: { from: `/courses/${id}` } });
      return;
    }

    setEnrolling(true);
    setError('');
    setSuccess('');

    try {
      await enrollmentApi.enroll({ studentId: user.id, courseId: course.id });
      setAlreadyEnrolled(true);
      setSuccess(`Successfully enrolled in "${course.title}"!`);
    } catch (err) {
      setError(err.message || 'Unable to enroll in this course');
    } finally {
      setEnrolling(false);
    }
  };

  if (loading) {
    return <div className="container">Loading course details...</div>;
  }

  if (!course) {
    return (
      <div className="container">
        <Alert type="error" message={error || 'Course not found'} />
        <Link to="/courses" className="btn btn-secondary">
          Back to Courses
        </Link>
      </div>
    );
  }

  return (
    <div className="container">
      <div style={{ marginBottom: '16px' }}>
        <Link to="/courses" className="btn btn-secondary btn-sm">
          ← Back to Courses
        </Link>
      </div>

      <Alert type="error" message={error} />
      <Alert type="success" message={success} />

      <div className="card">
        <span className="course-category">{course.category}</span>
        <h1 style={{ margin: '10px 0 8px' }}>{course.title}</h1>
        <p style={{ color: 'var(--muted)', marginBottom: '22px' }}>{course.description}</p>

        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))',
            gap: '16px',
            padding: '16px',
            background: 'var(--bg)',
            borderRadius: '8px',
            marginBottom: '24px'
          }}
        >
          <div>
            <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>Trainer</div>
            <strong>{course.trainer}</strong>
          </div>
          <div>
            <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>Duration</div>
            <strong>{course.duration}</strong>
          </div>
          <div>
            <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>Course Fee</div>
            <strong>
              ₹{Number(course.fee).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
            </strong>
          </div>
        </div>

        <div style={{ display: 'flex', gap: '12px', alignItems: 'center', flexWrap: 'wrap' }}>
          {alreadyEnrolled ? (
            <>
              <span className="status-badge">Already Enrolled</span>
              <Link to="/my-enrollments" className="btn btn-primary">
                Go to My Enrollments
              </Link>
            </>
          ) : (
            <button
              type="button"
              className="btn btn-primary"
              disabled={enrolling}
              onClick={handleEnroll}
            >
              {enrolling
                ? 'Enrolling...'
                : user
                  ? 'Enroll in Course'
                  : 'Login to Enroll'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
