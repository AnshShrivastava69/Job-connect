import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Link } from 'react-router-dom';
import ResumeUpload from '../components/ResumeUpload';
import SkillChips from '../components/SkillChips';
import { User, Briefcase, CheckCircle2, Clock, XCircle, FileText, Pencil } from 'lucide-react';

const SeekerDashboard = () => {
  const { user } = useAuth();
  const [applications, setApplications] = useState([]);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const [appRes, profileRes] = await Promise.all([
        api.get('/applications/my'),
        api.get('/users/me'),
      ]);
      setApplications(appRes.data.data || []);
      setProfile(profileRes.data.data || null);
    } catch (err) {
      console.error('Error fetching seeker data', err);
    } finally {
      setLoading(false);
    }
  };

  const STATUS_STYLES = {
    PENDING: { cls: 'bg-yellow-100 text-yellow-800', icon: Clock, label: 'Applied' },
    REVIEWING: { cls: 'bg-indigo-100 text-indigo-800', icon: Clock, label: 'Under review' },
    SHORTLISTED: { cls: 'bg-blue-100 text-blue-800', icon: CheckCircle2, label: 'Shortlisted' },
    HIRED: { cls: 'bg-green-100 text-green-800', icon: CheckCircle2, label: 'Hired' },
    REJECTED: { cls: 'bg-red-100 text-red-800', icon: XCircle, label: 'Rejected' },
  };

  const getStatusBadge = (status) => {
    const st = STATUS_STYLES[status] || STATUS_STYLES.PENDING;
    const Icon = st.icon;
    return (
      <span className={`px-3 py-1 text-xs font-bold rounded-full flex items-center space-x-1 w-fit ${st.cls}`}>
        <Icon className="w-3.5 h-3.5" />
        <span>{st.label}</span>
      </span>
    );
  };

  const countBy = (...statuses) => applications.filter((a) => statuses.includes(a.status)).length;

  if (loading) {
    return (
      <div className="text-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Welcome Banner */}
      <div className="bg-gradient-to-r from-blue-600 to-indigo-700 rounded-2xl p-8 text-white shadow-md flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold">Welcome back, {profile?.fullName || user.email}! 👋</h1>
          <p className="text-blue-100 text-sm mt-1">Track your job applications and profile activity</p>
        </div>
        <div className="bg-white/10 backdrop-blur-md px-4 py-2 rounded-xl border border-white/20 text-sm">
          <span className="font-semibold">Role:</span> Job Seeker
        </div>
      </div>

      {/* Summary tiles */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {[
          { label: 'Applied', value: applications.length, cls: 'text-gray-900' },
          { label: 'In review', value: countBy('PENDING', 'REVIEWING'), cls: 'text-yellow-600' },
          { label: 'Shortlisted / Hired', value: countBy('SHORTLISTED', 'HIRED'), cls: 'text-green-600' },
          { label: 'Rejected', value: countBy('REJECTED'), cls: 'text-red-600' },
        ].map((t) => (
          <div key={t.label} className="bg-white p-4 rounded-2xl border border-gray-100 shadow-sm">
            <p className={`text-2xl font-extrabold ${t.cls}`}>{t.value}</p>
            <p className="text-xs text-gray-500 font-medium mt-0.5">{t.label}</p>
          </div>
        ))}
      </div>

      {/* Profile Overview & Applications List */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column: Seeker Profile Info */}
        <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-4 h-fit">
          <h3 className="text-lg font-bold text-gray-900 border-b pb-3 flex items-center space-x-2">
            <User className="w-5 h-5 text-blue-600" />
            <span>Profile Summary</span>
            <Link to="/profile" className="ml-auto flex items-center space-x-1 text-xs font-bold text-blue-600 hover:text-blue-800">
              <Pencil className="w-3.5 h-3.5" />
              <span>Edit</span>
            </Link>
          </h3>

          <div className="space-y-3 text-sm">
            <div>
              <span className="text-gray-400 text-xs font-semibold uppercase">Full Name</span>
              <p className="font-semibold text-gray-800">{profile?.fullName || 'Not specified'}</p>
            </div>
            <div>
              <span className="text-gray-400 text-xs font-semibold uppercase">Email</span>
              <p className="font-semibold text-gray-800">{user.email}</p>
            </div>
            <div>
              <span className="text-gray-400 text-xs font-semibold uppercase">Skills</span>
              {profile?.skills ? (
                <SkillChips skills={profile.skills} className="mt-1" />
              ) : (
                <p className="text-xs mt-1">
                  <Link to="/profile" className="text-blue-600 font-semibold underline">Add your skills</Link>{' '}
                  <span className="text-gray-400">to see how well you match each job.</span>
                </p>
              )}
            </div>
            <div>
              <span className="text-gray-400 text-xs font-semibold uppercase">Bio</span>
              <p className="text-gray-600 text-xs mt-1">{profile?.bio || 'No bio added yet.'}</p>
            </div>
          </div>
        </div>

        {/* Resume */}
        <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-4 h-fit lg:col-start-1">
          <h3 className="text-lg font-bold text-gray-900 border-b pb-3 flex items-center space-x-2">
            <FileText className="w-5 h-5 text-blue-600" />
            <span>My Resume</span>
          </h3>
          <ResumeUpload profile={profile} onProfileChange={setProfile} />
        </div>

        {/* Right Column: Applications History */}
        <div className="lg:col-span-2 lg:row-span-2 lg:col-start-2 lg:row-start-1 bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-6">
          <div className="flex justify-between items-center border-b pb-4">
            <h3 className="text-lg font-bold text-gray-900 flex items-center space-x-2">
              <Briefcase className="w-5 h-5 text-blue-600" />
              <span>My Submitted Applications ({applications.length})</span>
            </h3>
          </div>

          {applications.length === 0 ? (
            <div className="text-center py-12 text-gray-500 space-y-2">
              <Briefcase className="w-10 h-10 text-gray-300 mx-auto" />
              <p className="font-medium">No applications submitted yet.</p>
              <p className="text-xs text-gray-400">Browse open jobs to apply!</p>
            </div>
          ) : (
            <div className="space-y-4">
              {applications.map((app) => (
                <div
                  key={app.id}
                  className="p-5 border border-gray-100 rounded-xl hover:bg-slate-50 transition-colors flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4"
                >
                  <div className="space-y-1">
                    <h4 className="font-bold text-gray-900 text-base">{app.jobTitle || 'Job Position'}</h4>
                    <p className="text-sm font-semibold text-blue-600">{app.companyName || 'Company'}</p>
                    <span className="text-xs text-gray-400 block">
                      Applied on {new Date(app.appliedAt).toLocaleDateString()}
                    </span>
                  </div>

                  <div>{getStatusBadge(app.status)}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default SeekerDashboard;
