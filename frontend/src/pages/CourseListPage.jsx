import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { courseApi } from '../api/client';
import Alert from '../components/Alert';

export default function CourseListPage() {
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadCourses = async (nextSearch = search, nextCategory = category) => {
    setLoading(true);
    setError('');
    try {
      const data = await courseApi.getAll({ search: nextSearch, category: nextCategory });
      setCourses(data);
    } catch (err) {
      setError(err.message || 'Failed to load courses');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    courseApi.getCategories().then(setCategories).catch(() => {});
    loadCourses('', 'All');
  }, []);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    loadCourses(search, category);
  };

  const handleCategoryChange = (e) => {
    const nextCategory = e.target.value;
    setCategory(nextCategory);
    loadCourses(search, nextCategory);
  };

  const handleReset = () => {
    setSearch('');
    setCategory('All');
    loadCourses('', 'All');
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Available Training Courses</h1>
          <p className="page-subtitle">Browse skill-building programs and enroll online.</p>
        </div>
      </div>

      <form className="filter-bar" onSubmit={handleSearchSubmit}>
        <input
          type="text"
          placeholder="Search by course title, category, or trainer..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <select value={category} onChange={handleCategoryChange} aria-label="Filter by category">
          <option value="All">All Categories</option>
          {categories.map((cat) => (
            <option key={cat} value={cat}>
              {cat}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">
          Search
        </button>
        {(search || category !== 'All') && (
          <button type="button" className="btn btn-secondary" onClick={handleReset}>
            Clear
          </button>
        )}
      </form>

      <Alert type="error" message={error} />

      {loading ? (
        <div className="card empty-state">Loading courses...</div>
      ) : courses.length === 0 ? (
        <div className="card empty-state">
          No courses match your search criteria. Try clearing filters.
        </div>
      ) : (
        <div className="courses-grid">
          {courses.map((course) => (
            <article key={course.id} className="card course-card">
              <div>
                <span className="course-category">{course.category}</span>
                <h2 className="course-title">{course.title}</h2>
                <p className="course-desc">{course.description}</p>
              </div>

              <div>
                <div className="course-meta">
                  <span>Trainer: {course.trainer}</span>
                  <span>{course.duration}</span>
                </div>
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    marginTop: '14px'
                  }}
                >
                  <span className="course-price">
                    ₹{Number(course.fee).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                  </span>
                  <Link to={`/courses/${course.id}`} className="btn btn-primary btn-sm">
                    View Details
                  </Link>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
