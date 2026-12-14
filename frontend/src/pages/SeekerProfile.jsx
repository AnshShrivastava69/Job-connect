import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import ResumeUpload from '../components/ResumeUpload';
import SkillChips from '../components/SkillChips';
import { User, Save, CheckCircle2, AlertCircle, ArrowLeft, FileText } from 'lucide-react';

const emptyForm = { fullName: '', bio: '', skills: '', location: '', phoneNumber: '', resumeLink: '' };

const SeekerProfile = () => {
  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [status, setStatus] = useState({ type: '', text: '' });

  useEffect(() => {
    (async () => {
      try {
        const res = await api.get('/users/me');
        const p = res.data.data;
        setProfile(p);
        setForm({
          fullName: p.fullName || '',
          bio: p.bio || '',
          skills: p.skills || '',
          location: p.location || '',
          phoneNumber: p.phoneNumber || '',
          resumeLink: p.resumeLink || '',
        });
      } catch {
        setStatus({ type: 'error', text: 'Could not load your profile.' });
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  const handleSave = async (e) => {
    e.preventDefault();
    setStatus({ type: '', text: '' });

    if (form.phoneNumber && !/^[0-9+\-\s]{7,15}$/.test(form.phoneNumber)) {
      setStatus({ type: 'error', text: 'Enter a valid phone number (7-15 digits).' });
      return;
    }
    if (form.resumeLink && !/^https?:\/\//i.test(form.resumeLink)) {
      setStatus({ type: 'error', text: 'Resume link must start with http:// or https://' });
      return;
    }

    setSaving(true);
    try {
      const res = await api.put('/users/me', form);
      setProfile(res.data.data);
      setStatus({ type: 'success', text: 'Profile saved.' });
    } catch (err) {
      setStatus({ type: 'error', text: err.response?.data?.message || 'Could not save profile.' });
    } finally {
      setSaving(false);
    }
  };

  // Profile completeness: 6 checks, equal weight
  const checks = [
    { label: 'Full name', done: !!form.fullName.trim() },
    { label: 'Skills', done: !!form.skills.trim() },
    { label: 'Bio', done: !!form.bio.trim() },
    { label: 'Location', done: !!form.location.trim() },
    { label: 'Phone', done: !!form.phoneNumber.trim() },
    { label: 'Resume', done: !!profile?.hasResumeFile || !!form.resumeLink.trim() },
  ];
  const pct = Math.round((checks.filter((c) => c.done).length / checks.length) * 100);

  if (loading) {
    return (
      <div className="text-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
      </div>
    );
  }

  const input = 'w-full p-2.5 border border-gray-200 rounded-xl outline-none text-sm focus:ring-2 focus:ring-blue-500';

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <Link to="/seeker-dashboard" className="inline-flex items-center space-x-2 text-sm text-gray-500 hover:text-blue-600 font-medium">
        <ArrowLeft className="w-4 h-4" />
        <span>Back to dashboard</span>
      </Link>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Form */}
        <form onSubmit={handleSave} className="lg:col-span-2 bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-5">
          <h1 className="text-xl font-bold text-gray-900 border-b pb-3 flex items-center space-x-2">
            <User className="w-5 h-5 text-blue-600" />
            <span>Edit Profile</span>
          </h1>

          {status.text && (
            <div
              className={`px-4 py-3 rounded-lg text-sm flex items-center space-x-2 border ${
                status.type === 'error' ? 'bg-red-50 border-red-200 text-red-700' : 'bg-green-50 border-green-200 text-green-700'
              }`}
            >
              {status.type === 'error' ? <AlertCircle className="w-4 h-4" /> : <CheckCircle2 className="w-4 h-4" />}
              <span>{status.text}</span>
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Full name</label>
              <input className={input} value={form.fullName} onChange={set('fullName')} maxLength={100} placeholder="Ansh Sharma" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Location</label>
              <input className={input} value={form.location} onChange={set('location')} maxLength={100} placeholder="Pune, India" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Phone</label>
              <input className={input} value={form.phoneNumber} onChange={set('phoneNumber')} maxLength={15} placeholder="+91 98765 43210" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Resume link (optional)</label>
              <input className={input} value={form.resumeLink} onChange={set('resumeLink')} maxLength={300} placeholder="https://drive.google.com/..." />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Skills</label>
            <input
              className={input}
              value={form.skills}
              onChange={set('skills')}
              maxLength={500}
              placeholder="Java, Spring Boot, React, SQL, Git"
            />
            <p className="text-[11px] text-gray-400 mt-1">Separate with commas. Used to calculate your match score on every job.</p>
            <SkillChips skills={form.skills} className="mt-2" />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Bio</label>
            <textarea className={input} rows={4} value={form.bio} onChange={set('bio')} placeholder="A short intro about you, your projects and what you are looking for..." />
          </div>

          <button
            type="submit"
            disabled={saving}
            className="bg-blue-600 hover:bg-blue-700 text-white font-bold px-6 py-2.5 rounded-xl shadow-sm flex items-center space-x-2 disabled:opacity-50"
          >
            <Save className="w-4 h-4" />
            <span>{saving ? 'Saving...' : 'Save Profile'}</span>
          </button>
        </form>

        {/* Side: completeness + resume */}
        <div className="space-y-6">
          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-3">
            <div className="flex justify-between items-center">
              <h3 className="font-bold text-gray-900">Profile strength</h3>
              <span className="text-sm font-bold text-blue-600">{pct}%</span>
            </div>
            <div className="h-2 bg-gray-100 rounded-full overflow-hidden">
              <div className="h-full bg-blue-600 transition-all" style={{ width: `${pct}%` }} />
            </div>
            <ul className="text-xs space-y-1">
              {checks.map((c) => (
                <li key={c.label} className={c.done ? 'text-green-700' : 'text-gray-400'}>
                  {c.done ? '✓' : '○'} {c.label}
                </li>
              ))}
            </ul>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-3">
            <h3 className="font-bold text-gray-900 flex items-center space-x-2">
              <FileText className="w-4 h-4 text-blue-600" />
              <span>Resume</span>
            </h3>
            <ResumeUpload profile={profile} onProfileChange={setProfile} />
          </div>
        </div>
      </div>
    </div>
  );
};

export default SeekerProfile;
