import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { Search, MapPin, DollarSign, Calendar, Briefcase, Filter, X } from 'lucide-react';
import MatchBadge from '../components/MatchBadge';
import SkillChips from '../components/SkillChips';

const JobListings = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [locationTerm, setLocationTerm] = useState('');
  const [skillTerm, setSkillTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState('');
  const [sort, setSort] = useState('newest');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Text filters are applied after the user stops typing (400 ms)
  const [debounced, setDebounced] = useState({ q: '', location: '', skill: '' });
  useEffect(() => {
    const t = setTimeout(() => {
      const next = { q: searchTerm.trim(), location: locationTerm.trim(), skill: skillTerm.trim() };
      setDebounced((prev) => {
        if (prev.q === next.q && prev.location === next.location && prev.skill === next.skill) return prev;
        setPage(0);
        return next;
      });
    }, 400);
    return () => clearTimeout(t);
  }, [searchTerm, locationTerm, skillTerm]);

  useEffect(() => {
    fetchJobs();
  }, [debounced, typeFilter, sort, page]);

  const fetchJobs = async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 9, sort };
      if (typeFilter) params.type = typeFilter;
      if (debounced.q) params.q = debounced.q;
      if (debounced.location) params.location = debounced.location;
      if (debounced.skill) params.skill = debounced.skill;

      const response = await api.get('/jobs', { params });
      const { content, totalPages: total, totalElements: count } = response.data.data;
      setJobs(content || []);
      setTotalPages(total || 0);
      setTotalElements(count || 0);
    } catch (err) {
      setError('Failed to load job listings. Make sure backend is running.');
    } finally {
      setLoading(false);
    }
  };

  const hasFilters = searchTerm || locationTerm || skillTerm || typeFilter;
  const clearFilters = () => {
    setSearchTerm('');
    setLocationTerm('');
    setSkillTerm('');
    setTypeFilter('');
    setSort('newest');
    setPage(0);
  };

  const filteredJobs = jobs; // filtering now happens on the server

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Search & Filter Header */}
      <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-4">
        <div className="flex justify-between items-center">
          <h1 className="text-2xl font-bold text-gray-900">Explore Open Positions</h1>
          {hasFilters && (
            <button onClick={clearFilters} className="flex items-center space-x-1 text-xs font-bold text-red-600 hover:text-red-800">
              <X className="w-3.5 h-3.5" />
              <span>Clear filters</span>
            </button>
          )}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-12 gap-3">
          <div className="md:col-span-5 relative">
            <Search className="w-5 h-5 text-gray-400 absolute left-3 top-3.5" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Job title, company or keyword..."
              className="w-full pl-10 pr-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm"
            />
          </div>
          <div className="md:col-span-3 relative">
            <MapPin className="w-5 h-5 text-gray-400 absolute left-3 top-3.5" />
            <input
              type="text"
              value={locationTerm}
              onChange={(e) => setLocationTerm(e.target.value)}
              placeholder="Location"
              className="w-full pl-10 pr-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm"
            />
          </div>
          <div className="md:col-span-4">
            <input
              type="text"
              value={skillTerm}
              onChange={(e) => setSkillTerm(e.target.value)}
              placeholder="Skill (e.g. React, Java)"
              className="w-full px-4 py-3 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm"
            />
          </div>
        </div>

        <div className="flex flex-col sm:flex-row sm:items-center gap-3 justify-between">
          <div className="flex items-center space-x-2">
            <Filter className="w-5 h-5 text-gray-500" />
            <select
              value={typeFilter}
              onChange={(e) => {
                setTypeFilter(e.target.value);
                setPage(0);
              }}
              className="py-2.5 px-4 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white font-medium text-gray-700"
            >
              <option value="">All Types (Jobs & Internships)</option>
              <option value="JOB">Full-Time Jobs Only</option>
              <option value="INTERNSHIP">Internships Only</option>
            </select>
            <select
              value={sort}
              onChange={(e) => {
                setSort(e.target.value);
                setPage(0);
              }}
              className="py-2.5 px-4 border border-gray-200 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm bg-white font-medium text-gray-700"
            >
              <option value="newest">Newest first</option>
              <option value="oldest">Oldest first</option>
            </select>
          </div>
          {!loading && !error && (
            <span className="text-xs text-gray-500 font-medium">
              {totalElements} {totalElements === 1 ? 'result' : 'results'}
            </span>
          )}
        </div>
      </div>

      {/* Content State */}
      {loading ? (
        <div className="text-center py-16">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-500 text-sm">Loading listings...</p>
        </div>
      ) : error ? (
        <div className="bg-red-50 border border-red-200 text-red-700 p-6 rounded-2xl text-center">
          <p>{error}</p>
        </div>
      ) : filteredJobs.length === 0 ? (
        <div className="bg-white p-12 rounded-2xl text-center border border-gray-100 space-y-3">
          <Briefcase className="w-12 h-12 text-gray-300 mx-auto" />
          <h3 className="text-lg font-bold text-gray-800">No Job Listings Found</h3>
          <p className="text-sm text-gray-500 max-w-sm mx-auto">
            Try adjusting your search terms or filter selection.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredJobs.map((job) => (
            <div
              key={job.id}
              className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-all flex flex-col justify-between"
            >
              <div className="space-y-3">
                <div className="flex justify-between items-start">
                  <span
                    className={`px-3 py-1 rounded-full text-xs font-bold tracking-wide ${
                      job.type === 'INTERNSHIP'
                        ? 'bg-purple-100 text-purple-700'
                        : 'bg-blue-100 text-blue-700'
                    }`}
                  >
                    {job.type}
                  </span>
                  <span className="text-xs font-medium text-gray-400 flex items-center space-x-1">
                    <Calendar className="w-3.5 h-3.5" />
                    <span>{job.createdAt ? new Date(job.createdAt).toLocaleDateString() : 'Recent'}</span>
                  </span>
                </div>
                <MatchBadge score={job.matchScore} />

                <h3 className="text-xl font-bold text-gray-900 hover:text-blue-600 transition-colors">
                  <Link to={`/jobs/${job.id}`}>{job.title}</Link>
                </h3>

                <p className="text-sm font-semibold text-gray-600">
                  {job.companyName || 'Verified Employer'}
                  {job.source && <span className="ml-2 text-xs font-semibold bg-indigo-50 text-indigo-600 px-2 py-0.5 rounded-md">via {job.source}</span>}
                </p>

                <div className="flex flex-wrap gap-3 text-xs text-gray-500 pt-2">
                  <span className="flex items-center space-x-1 bg-gray-50 px-2.5 py-1 rounded-md">
                    <MapPin className="w-3.5 h-3.5 text-gray-400" />
                    <span>{job.location || 'Remote'}</span>
                  </span>
                  {job.salaryRange && (
                    <span className="flex items-center space-x-1 bg-gray-50 px-2.5 py-1 rounded-md text-green-700 font-semibold">
                      <DollarSign className="w-3.5 h-3.5" />
                      <span>{job.salaryRange}</span>
                    </span>
                  )}
                </div>

                <p className="text-sm text-gray-600 line-clamp-2 pt-2">
                  {job.description}
                </p>
                <SkillChips skills={job.skillsRequired} className="pt-1" />
              </div>

              <div className="pt-6 border-t border-gray-100 mt-4">
                {job.externalUrl ? (
                  <div className="grid grid-cols-2 gap-2">
                    <Link
                      to={`/jobs/${job.id}`}
                      className="block text-center bg-gray-50 hover:bg-gray-100 text-gray-700 font-bold py-2.5 rounded-xl transition-all text-sm"
                    >
                      Details
                    </Link>
                    <a
                      href={job.externalUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="block text-center bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 rounded-xl transition-all text-sm"
                    >
                      Apply on {job.source} ↗
                    </a>
                  </div>
                ) : (
                  <Link
                    to={`/jobs/${job.id}`}
                    className="block text-center bg-blue-50 hover:bg-blue-600 text-blue-600 hover:text-white font-bold py-2.5 rounded-xl transition-all text-sm"
                  >
                    View Details & Apply
                  </Link>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center space-x-2 pt-4">
          <button
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
            className="px-4 py-2 border rounded-lg text-sm font-medium bg-white disabled:opacity-50"
          >
            Previous
          </button>
          <span className="px-4 py-2 text-sm text-gray-600 font-medium">
            Page {page + 1} of {totalPages}
          </span>
          <button
            disabled={page + 1 >= totalPages}
            onClick={() => setPage(page + 1)}
            className="px-4 py-2 border rounded-lg text-sm font-medium bg-white disabled:opacity-50"
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
};

export default JobListings;
