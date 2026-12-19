import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Building2, MapPin, DollarSign, Calendar, Send, CheckCircle2, AlertCircle, ArrowLeft, FileText, Target, Clock, ExternalLink } from 'lucide-react';
import SkillChips from '../components/SkillChips';

const JobDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [coverLetter, setCoverLetter] = useState('');
  const [applySuccess, setApplySuccess] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [myProfile, setMyProfile] = useState(null); // seeker's own profile (resume status)

  useEffect(() => {
    fetchJobDetail();
  }, [id]);

  useEffect(() => {
    if (user?.role === 'ROLE_SEEKER') {
      api.get('/users/me').then((res) => setMyProfile(res.data.data)).catch(() => {});
    }
  }, [user]);

  const hasResume = !!(myProfile?.hasResumeFile || myProfile?.resumeLink);
  const isSeeker = user?.role === 'ROLE_SEEKER';

  const fetchJobDetail = async () => {
    try {
      const response = await api.get(`/jobs/${id}`);
      setJob(response.data.data);
    } catch (err) {
      setError('Job listing not found');
    } finally {
      setLoading(false);
    }
  };

  const handleApply = async (e) => {
    e.preventDefault();
    if (!user) {
      navigate('/login');
      return;
    }

    if (user.role !== 'ROLE_SEEKER') {
      setError('Only registered Job Seekers can submit applications.');
      return;
    }

    if (myProfile && !hasResume) {
      setError('Please upload your resume in your profile before applying.');
      return;
    }

    setSubmitting(true);
    setError('');

    try {
      await api.post(`/applications/${id}`, { coverLetter });
      setApplySuccess(true);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit application.');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="text-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
      </div>
    );
  }

  if (error || !job) {
    return (
      <div className="max-w-3xl mx-auto py-12 px-4 text-center space-y-4">
        <AlertCircle className="w-12 h-12 text-red-500 mx-auto" />
        <h2 className="text-xl font-bold text-gray-800">{error || 'Job not found'}</h2>
        <button
          onClick={() => navigate('/jobs')}
          className="bg-blue-600 text-white font-bold px-6 py-2.5 rounded-xl text-sm"
        >
          Back to Listings
        </button>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-6">
      <button
        onClick={() => navigate(-1)}
        className="flex items-center space-x-2 text-sm text-gray-500 hover:text-blue-600 font-medium transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>Back</span>
      </button>

      {/* Main Card */}
      <div className="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm space-y-6">
        <div className="flex flex-col sm:flex-row justify-between items-start gap-4 pb-6 border-b border-gray-100">
          <div className="space-y-2">
            <span
              className={`px-3 py-1 rounded-full text-xs font-bold tracking-wide ${
                job.type === 'INTERNSHIP' ? 'bg-purple-100 text-purple-700' : 'bg-blue-100 text-blue-700'
              }`}
            >
              {job.type}
            </span>
            <h1 className="text-3xl font-extrabold text-gray-900">{job.title}</h1>
            <p className="text-lg font-semibold text-gray-700 flex items-center space-x-2">
              <Building2 className="w-5 h-5 text-gray-400" />
              <span>{job.companyName || 'Verified Employer'}</span>
              {job.source && <span className="text-xs font-semibold bg-indigo-50 text-indigo-600 px-2 py-0.5 rounded-md">via {job.source}</span>}
            </p>
          </div>

          <div className="flex flex-col items-end space-y-2">
            <span className="text-xs text-gray-400 flex items-center space-x-1">
              <Calendar className="w-3.5 h-3.5" />
              <span>Posted {new Date(job.createdAt).toLocaleDateString()}</span>
            </span>
            <span className="px-3 py-1 bg-green-50 text-green-700 text-xs font-bold rounded-full border border-green-200">
              {job.status}
            </span>
          </div>
        </div>

        {/* Metadata Tags */}
        <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 p-4 bg-slate-50 rounded-xl">
          <div>
            <span className="text-xs text-gray-400 uppercase font-semibold">Location</span>
            <p className="text-sm font-semibold text-gray-800 flex items-center space-x-1 mt-0.5">
              <MapPin className="w-4 h-4 text-gray-500" />
              <span>{job.location || 'Remote'}</span>
            </p>
          </div>

          <div>
            <span className="text-xs text-gray-400 uppercase font-semibold">Salary / Stipend</span>
            <p className="text-sm font-semibold text-green-700 flex items-center space-x-1 mt-0.5">
              <DollarSign className="w-4 h-4 text-green-600" />
              <span>{job.salaryRange || 'Competitive'}</span>
            </p>
          </div>

          <div>
            <span className="text-xs text-gray-400 uppercase font-semibold">Listing Type</span>
            <p className="text-sm font-semibold text-gray-800 mt-0.5">{job.type}</p>
          </div>

          {job.experienceRequired && (
            <div>
              <span className="text-xs text-gray-400 uppercase font-semibold">Experience</span>
              <p className="text-sm font-semibold text-gray-800 mt-0.5">{job.experienceRequired}</p>
            </div>
          )}

          {job.deadline && (
            <div>
              <span className="text-xs text-gray-400 uppercase font-semibold">Apply by</span>
              <p className="text-sm font-semibold text-gray-800 flex items-center space-x-1 mt-0.5">
                <Clock className="w-4 h-4 text-gray-500" />
                <span>{new Date(job.deadline).toLocaleDateString()}</span>
              </p>
            </div>
          )}
        </div>

        {/* Skill match */}
        {job.skillsRequired && (
          <div className="space-y-3">
            <h3 className="text-lg font-bold text-gray-900">Skills required</h3>
            {isSeeker && job.matchScore !== null && job.matchScore !== undefined ? (
              <div className="p-4 border border-gray-100 rounded-xl space-y-3 bg-white">
                <div className="flex items-center justify-between">
                  <span className="flex items-center space-x-2 text-sm font-bold text-gray-800">
                    <Target className="w-4 h-4 text-blue-600" />
                    <span>Your skill match</span>
                  </span>
                  <span className={`text-lg font-extrabold ${job.matchScore >= 70 ? 'text-green-600' : job.matchScore >= 40 ? 'text-yellow-600' : 'text-gray-500'}`}>
                    {job.matchScore}%
                  </span>
                </div>
                <div className="h-2 bg-gray-100 rounded-full overflow-hidden">
                  <div
                    className={`h-full ${job.matchScore >= 70 ? 'bg-green-500' : job.matchScore >= 40 ? 'bg-yellow-500' : 'bg-gray-400'}`}
                    style={{ width: `${job.matchScore}%` }}
                  />
                </div>
                <div className="flex flex-wrap gap-1.5">
                  {(job.matchedSkills || []).map((sk) => (
                    <span key={`m-${sk}`} className="px-2 py-0.5 text-[11px] font-semibold rounded-md bg-green-100 text-green-800 border border-green-200">
                      ✓ {sk}
                    </span>
                  ))}
                  {(job.missingSkills || []).map((sk) => (
                    <span key={`x-${sk}`} className="px-2 py-0.5 text-[11px] font-semibold rounded-md bg-red-50 text-red-700 border border-red-200">
                      ✗ {sk}
                    </span>
                  ))}
                </div>
                {(job.missingSkills || []).length > 0 && (
                  <p className="text-xs text-gray-500">
                    Add missing skills you already have in{' '}
                    <Link to="/profile" className="text-blue-600 font-semibold underline">your profile</Link>.
                  </p>
                )}
              </div>
            ) : (
              <SkillChips skills={job.skillsRequired} />
            )}
          </div>
        )}

        {/* Job Description */}
        <div className="space-y-3">
          <h3 className="text-lg font-bold text-gray-900">Description</h3>
          <p className="text-gray-700 leading-relaxed whitespace-pre-line text-sm">{job.description}</p>
        </div>

        {/* Imported job: apply on the original site */}
        {job.externalUrl && (
          <div className="pt-6 border-t border-gray-100 space-y-3">
            <h3 className="text-lg font-bold text-gray-900">Apply</h3>
            <p className="text-sm text-gray-500">This job is listed on {job.source}. You will apply on the original site.</p>
            <a
              href={job.externalUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center space-x-2 bg-blue-600 hover:bg-blue-700 text-white font-bold px-8 py-3 rounded-xl shadow-md transition-all"
            >
              <ExternalLink className="w-4 h-4" />
              <span>Apply on {job.source}</span>
            </a>
          </div>
        )}

        {/* Application Form */}
        {!job.externalUrl && (
        <div className="pt-6 border-t border-gray-100 space-y-4">
          <h3 className="text-lg font-bold text-gray-900">Submit Application</h3>

          {applySuccess ? (
            <div className="bg-green-50 border border-green-200 text-green-800 p-6 rounded-2xl flex items-center space-x-3">
              <CheckCircle2 className="w-8 h-8 text-green-600 flex-shrink-0" />
              <div>
                <h4 className="font-bold text-base">Application Submitted Successfully!</h4>
                <p className="text-sm text-green-700">
                  The employer has received your application. Track status in your Seeker Dashboard.
                </p>
              </div>
            </div>
          ) : (
            <form onSubmit={handleApply} className="space-y-4">
              {error && (
                <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg text-sm flex items-center space-x-2">
                  <AlertCircle className="w-5 h-5 flex-shrink-0" />
                  <span>{error}</span>
                </div>
              )}

              {isSeeker && myProfile && (
                hasResume ? (
                  <div className="flex items-center space-x-2 text-sm bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg">
                    <FileText className="w-4 h-4 flex-shrink-0" />
                    <span>
                      Applying with: <strong>{myProfile.hasResumeFile ? myProfile.resumeOriginalName : 'your resume link'}</strong>{' '}
                      <Link to="/profile" className="underline text-green-700">(change)</Link>
                    </span>
                  </div>
                ) : (
                  <div className="flex items-center space-x-2 text-sm bg-yellow-50 border border-yellow-200 text-yellow-800 px-4 py-3 rounded-lg">
                    <AlertCircle className="w-4 h-4 flex-shrink-0" />
                    <span>
                      You need a resume to apply.{' '}
                      <Link to="/profile" className="font-bold underline">Upload your resume</Link>
                    </span>
                  </div>
                )
              )}

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Cover Letter / Introduction (Optional)
                </label>
                <textarea
                  rows={4}
                  value={coverLetter}
                  onChange={(e) => setCoverLetter(e.target.value)}
                  placeholder="Explain why you are a great fit for this position..."
                  className="w-full p-3 border border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none text-sm"
                />
              </div>

              <button
                type="submit"
                disabled={submitting || (isSeeker && !!myProfile && !hasResume)}
                className="w-full sm:w-auto bg-blue-600 hover:bg-blue-700 text-white font-bold px-8 py-3 rounded-xl shadow-md transition-all flex items-center justify-center space-x-2 disabled:opacity-50"
              >
                <Send className="w-4 h-4" />
                <span>{submitting ? 'Submitting Application...' : 'Apply Now'}</span>
              </button>
            </form>
          )}
        </div>
        )}
      </div>
    </div>
  );
};

export default JobDetail;
