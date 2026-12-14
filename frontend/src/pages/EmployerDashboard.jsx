import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Building2, PlusCircle, Briefcase, Users, CheckCircle2, XCircle, AlertCircle, FileText, Trash2, Lock, Unlock } from 'lucide-react';
import SkillChips from '../components/SkillChips';

const EmployerDashboard = () => {
  const { user } = useAuth();
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showApplicantsModal, setShowApplicantsModal] = useState(false);
  const [selectedJob, setSelectedJob] = useState(null);
  const [applicants, setApplicants] = useState([]);

  // Create Job Form State
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [type, setType] = useState('JOB');
  const [location, setLocation] = useState('');
  const [salary, setSalary] = useState('');
  const [skillsRequired, setSkillsRequired] = useState('');
  const [experienceRequired, setExperienceRequired] = useState('');
  const [deadline, setDeadline] = useState('');
  const [createError, setCreateError] = useState('');

  useEffect(() => {
    fetchEmployerJobs();
  }, []);

  const fetchEmployerJobs = async () => {
    try {
      const response = await api.get('/jobs/my');
      setJobs(response.data.data.content || []);
    } catch (err) {
      console.error('Error fetching employer jobs', err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateJob = async (e) => {
    e.preventDefault();
    setCreateError('');

    try {
      await api.post('/jobs', {
        title,
        description,
        type,
        location,
        salaryRange: salary,
        skillsRequired,
        experienceRequired,
        deadline: deadline || null,
      });
      setShowCreateModal(false);
      setTitle('');
      setDescription('');
      setLocation('');
      setSalary('');
      setSkillsRequired('');
      setExperienceRequired('');
      setDeadline('');
      fetchEmployerJobs();
    } catch (err) {
      setCreateError(err.response?.data?.message || 'Failed to create job listing');
    }
  };

  const handleToggleStatus = async (job) => {
    const next = job.status === 'OPEN' ? 'CLOSED' : 'OPEN';
    try {
      await api.put(`/jobs/${job.id}`, { status: next });
      setJobs((prev) => prev.map((j) => (j.id === job.id ? { ...j, status: next } : j)));
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update listing.');
    }
  };

  const handleDeleteJob = async (job) => {
    if (!window.confirm(`Delete "${job.title}" and all its applications? This cannot be undone.`)) return;
    try {
      await api.delete(`/jobs/${job.id}`);
      setJobs((prev) => prev.filter((j) => j.id !== job.id));
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete listing.');
    }
  };

  const handleViewApplicants = async (job) => {
    setSelectedJob(job);
    try {
      const response = await api.get(`/jobs/${job.id}/applications`);
      setApplicants(response.data.data || []);
      setShowApplicantsModal(true);
    } catch (err) {
      alert('Failed to fetch applicants for this job.');
    }
  };

  const handleDownloadResume = async (app) => {
    try {
      const res = await api.get(`/applications/${app.id}/resume`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      const cd = res.headers['content-disposition'] || '';
      const m = cd.match(/filename\*=UTF-8''([^;]+)/i);
      a.download = m ? decodeURIComponent(m[1]) : `${app.seekerName || 'applicant'}-resume`;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch {
      alert('Could not download resume.');
    }
  };

  const handleUpdateApplicantStatus = async (applicationId, status) => {
    try {
      await api.put(`/applications/${applicationId}/status`, { status });
      // Refresh applicants list locally
      setApplicants((prev) =>
        prev.map((app) => (app.id === applicationId ? { ...app, status } : app))
      );
    } catch (err) {
      alert('Failed to update status.');
    }
  };

  if (loading) {
    return (
      <div className="text-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Employer Header */}
      <div className="bg-gradient-to-r from-indigo-700 to-blue-800 rounded-2xl p-8 text-white shadow-md flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold flex items-center space-x-2">
            <Building2 className="w-6 h-6" />
            <span>Employer Management Portal</span>
          </h1>
          <p className="text-indigo-100 text-sm mt-1">Post openings and review applicant profiles</p>
        </div>

        <button
          onClick={() => setShowCreateModal(true)}
          className="bg-white text-indigo-700 hover:bg-indigo-50 font-bold px-5 py-2.5 rounded-xl shadow-md transition-all flex items-center space-x-2 text-sm"
        >
          <PlusCircle className="w-4 h-4" />
          <span>Post New Job / Internship</span>
        </button>
      </div>

      {/* Posted Jobs Grid */}
      <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-6">
        <h3 className="text-lg font-bold text-gray-900 border-b pb-4">
          Your Posted Openings ({jobs.length})
        </h3>

        {jobs.length === 0 ? (
          <div className="text-center py-12 text-gray-500 space-y-2">
            <Briefcase className="w-10 h-10 text-gray-300 mx-auto" />
            <p className="font-medium">No job listings posted yet.</p>
            <p className="text-xs text-gray-400">Click "Post New Job" above to create your first listing!</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {jobs.map((job) => (
              <div
                key={job.id}
                className="border border-gray-100 p-6 rounded-2xl bg-slate-50 space-y-4 flex flex-col justify-between"
              >
                <div className="space-y-2">
                  <div className="flex justify-between items-center">
                    <span className="px-3 py-1 bg-blue-100 text-blue-700 text-xs font-bold rounded-full">
                      {job.type}
                    </span>
                    <span
                      className={`text-xs font-bold px-2.5 py-1 rounded-full border ${
                        job.status === 'OPEN'
                          ? 'text-green-700 bg-green-50 border-green-200'
                          : 'text-gray-600 bg-gray-100 border-gray-200'
                      }`}
                    >
                      {job.status}
                    </span>
                  </div>

                  <h4 className="text-xl font-bold text-gray-900">{job.title}</h4>
                  <p className="text-xs text-gray-500">{job.location || 'Remote'} • {job.salaryRange || 'Salary not specified'}</p>
                </div>

                <div className="pt-4 border-t border-gray-200 space-y-2">
                  <button
                    onClick={() => handleViewApplicants(job)}
                    className="w-full bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-2.5 rounded-xl text-sm transition-all flex items-center justify-center space-x-2 shadow-sm"
                  >
                    <Users className="w-4 h-4" />
                    <span>View Applications</span>
                  </button>
                  <div className="flex gap-2">
                    <button
                      onClick={() => handleToggleStatus(job)}
                      className="flex-1 flex items-center justify-center space-x-1 text-xs font-bold py-2 rounded-lg border border-gray-200 bg-white text-gray-700 hover:bg-gray-50"
                    >
                      {job.status === 'OPEN' ? <Lock className="w-3.5 h-3.5" /> : <Unlock className="w-3.5 h-3.5" />}
                      <span>{job.status === 'OPEN' ? 'Close listing' : 'Reopen listing'}</span>
                    </button>
                    <button
                      onClick={() => handleDeleteJob(job)}
                      className="flex items-center justify-center space-x-1 text-xs font-bold px-3 py-2 rounded-lg border border-red-200 bg-white text-red-600 hover:bg-red-50"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      <span>Delete</span>
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Create Job Modal */}
      {showCreateModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white max-w-lg w-full p-6 rounded-2xl shadow-xl space-y-4 max-h-[90vh] overflow-y-auto">
            <h3 className="text-xl font-bold text-gray-900">Post New Listing</h3>

            {createError && (
              <div className="bg-red-50 text-red-700 text-sm p-3 rounded-lg flex items-center space-x-2">
                <AlertCircle className="w-4 h-4" />
                <span>{createError}</span>
              </div>
            )}

            <form onSubmit={handleCreateJob} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Job Title</label>
                <input
                  type="text"
                  required
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="e.g. Software Engineer Intern"
                  className="w-full p-2.5 border rounded-xl outline-none text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Listing Type</label>
                <select
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                  className="w-full p-2.5 border rounded-xl outline-none text-sm bg-white"
                >
                  <option value="JOB">Full-Time Job</option>
                  <option value="INTERNSHIP">Internship</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Location</label>
                <input
                  type="text"
                  value={location}
                  onChange={(e) => setLocation(e.target.value)}
                  placeholder="Bangalore, India or Remote"
                  className="w-full p-2.5 border rounded-xl outline-none text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Salary / Stipend</label>
                <input
                  type="text"
                  value={salary}
                  onChange={(e) => setSalary(e.target.value)}
                  placeholder="₹30,000 / month or ₹8 LPA"
                  className="w-full p-2.5 border rounded-xl outline-none text-sm"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Required Skills</label>
                <input
                  type="text"
                  value={skillsRequired}
                  onChange={(e) => setSkillsRequired(e.target.value)}
                  placeholder="Java, Spring Boot, SQL (comma separated)"
                  className="w-full p-2.5 border rounded-xl outline-none text-sm"
                />
                <p className="text-[11px] text-gray-400 mt-1">Seekers see a match score based on these.</p>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Experience</label>
                  <input
                    type="text"
                    value={experienceRequired}
                    onChange={(e) => setExperienceRequired(e.target.value)}
                    placeholder="Freshers OK / 0-2 years"
                    className="w-full p-2.5 border rounded-xl outline-none text-sm"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Apply by</label>
                  <input
                    type="date"
                    value={deadline}
                    onChange={(e) => setDeadline(e.target.value)}
                    className="w-full p-2.5 border rounded-xl outline-none text-sm"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  rows={4}
                  required
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Describe role responsibilities and requirements..."
                  className="w-full p-2.5 border rounded-xl outline-none text-sm"
                />
              </div>

              <div className="flex justify-end space-x-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 text-gray-600 font-medium text-sm"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="bg-indigo-600 text-white font-bold px-6 py-2 rounded-xl text-sm shadow-md"
                >
                  Publish Listing
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* View Applicants Modal */}
      {showApplicantsModal && selectedJob && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-50 p-4">
          <div className="bg-white max-w-2xl w-full p-6 rounded-2xl shadow-xl space-y-4 max-h-[90vh] overflow-y-auto">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-xl font-bold text-gray-900">
                Applicants for {selectedJob.title}
              </h3>
              <button
                onClick={() => setShowApplicantsModal(false)}
                className="text-gray-400 hover:text-gray-600 font-bold"
              >
                ✕
              </button>
            </div>

            {applicants.length === 0 ? (
              <p className="text-center text-gray-500 py-8 text-sm">No applications received yet.</p>
            ) : (
              <div className="space-y-4">
                {applicants.map((app) => (
                  <div key={app.id} className="p-4 border rounded-xl bg-slate-50 space-y-2">
                    <div className="flex justify-between items-start">
                      <div>
                        <h5 className="font-bold text-gray-900">{app.seekerName || app.seekerEmail || 'Seeker'}</h5>
                        <p className="text-xs text-gray-500">{app.seekerEmail}</p>
                      </div>
                      <span
                        className={`text-xs font-bold px-2.5 py-1 rounded-full ${
                          { PENDING: 'bg-yellow-100 text-yellow-800', REVIEWING: 'bg-indigo-100 text-indigo-800',
                            SHORTLISTED: 'bg-blue-100 text-blue-800', HIRED: 'bg-green-100 text-green-800',
                            REJECTED: 'bg-red-100 text-red-800' }[app.status] || 'bg-gray-100 text-gray-700'
                        }`}
                      >
                        {app.status}
                      </span>
                    </div>

                    <SkillChips skills={app.seekerSkills} />

                    {app.coverLetter && (
                      <p className="text-xs text-gray-600 bg-white p-2.5 rounded-lg border italic">
                        "{app.coverLetter}"
                      </p>
                    )}

                    <div className="flex flex-wrap items-center gap-2 text-xs">
                      {app.seekerHasResumeFile ? (
                        <button
                          onClick={() => handleDownloadResume(app)}
                          className="flex items-center space-x-1 text-blue-700 font-bold bg-blue-50 border border-blue-100 px-3 py-1.5 rounded-lg hover:bg-blue-100"
                        >
                          <FileText className="w-3.5 h-3.5" />
                          <span>Download Resume</span>
                        </button>
                      ) : app.seekerResumeLink ? null : (
                        <span className="text-gray-400">No resume provided</span>
                      )}
                      {app.seekerResumeLink && (
                        <a
                          href={app.seekerResumeLink}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-blue-700 font-bold underline"
                        >
                          Resume link
                        </a>
                      )}
                    </div>

                    <div className="flex flex-wrap gap-2 pt-2">
                      <button
                        onClick={() => handleUpdateApplicantStatus(app.id, 'REVIEWING')}
                        className="bg-indigo-600 text-white text-xs font-bold px-3 py-1.5 rounded-lg hover:bg-indigo-700"
                      >
                        Reviewing
                      </button>
                      <button
                        onClick={() => handleUpdateApplicantStatus(app.id, 'SHORTLISTED')}
                        className="bg-green-600 text-white text-xs font-bold px-3 py-1.5 rounded-lg hover:bg-green-700"
                      >
                        Shortlist
                      </button>
                      <button
                        onClick={() => handleUpdateApplicantStatus(app.id, 'HIRED')}
                        className="bg-emerald-700 text-white text-xs font-bold px-3 py-1.5 rounded-lg hover:bg-emerald-800"
                      >
                        Hire
                      </button>
                      <button
                        onClick={() => handleUpdateApplicantStatus(app.id, 'REJECTED')}
                        className="bg-red-600 text-white text-xs font-bold px-3 py-1.5 rounded-lg hover:bg-red-700"
                      >
                        Reject
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default EmployerDashboard;
