import React, { useState } from 'react';
import api from '../services/api';
import { FileText, Upload, Trash2, Download } from 'lucide-react';

const MAX_RESUME_MB = 5;

/**
 * Upload / replace / download / remove the seeker's resume.
 * Props: profile (from GET /users/me) and onProfileChange(newProfile)
 */
const ResumeUpload = ({ profile, onProfileChange }) => {
  const [uploading, setUploading] = useState(false);
  const [msg, setMsg] = useState({ type: '', text: '' });

  const handleUpload = async (e) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;

    const ext = file.name.split('.').pop().toLowerCase();
    if (!['pdf', 'doc', 'docx'].includes(ext)) {
      setMsg({ type: 'error', text: 'Only PDF, DOC or DOCX files are allowed.' });
      return;
    }
    if (file.size > MAX_RESUME_MB * 1024 * 1024) {
      setMsg({ type: 'error', text: `File must be ${MAX_RESUME_MB} MB or smaller.` });
      return;
    }

    const form = new FormData();
    form.append('file', file);
    setUploading(true);
    setMsg({ type: '', text: '' });
    try {
      await api.post('/users/me/resume', form, { headers: { 'Content-Type': 'multipart/form-data' } });
      const res = await api.get('/users/me');
      onProfileChange(res.data.data);
      setMsg({ type: 'success', text: 'Resume uploaded successfully.' });
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Upload failed. Please try again.' });
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async () => {
    if (!window.confirm('Remove your uploaded resume?')) return;
    try {
      await api.delete('/users/me/resume');
      onProfileChange({ ...profile, hasResumeFile: false, resumeOriginalName: null });
      setMsg({ type: 'success', text: 'Resume removed.' });
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Could not remove resume.' });
    }
  };

  const handleDownload = async () => {
    try {
      const res = await api.get('/users/me/resume', { responseType: 'blob' });
      const url = window.URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      a.download = profile?.resumeOriginalName || 'resume';
      a.click();
      window.URL.revokeObjectURL(url);
    } catch {
      setMsg({ type: 'error', text: 'Could not download resume.' });
    }
  };

  return (
    <div className="space-y-4">
      {profile?.hasResumeFile ? (
        <div className="flex items-center justify-between gap-3 p-3 bg-blue-50 border border-blue-100 rounded-xl">
          <div className="flex items-center space-x-2 min-w-0">
            <FileText className="w-5 h-5 text-blue-600 shrink-0" />
            <span className="text-sm font-semibold text-gray-800 truncate">{profile.resumeOriginalName}</span>
          </div>
          <div className="flex space-x-1 shrink-0">
            <button type="button" onClick={handleDownload} title="Download" className="p-1.5 text-blue-600 hover:bg-blue-100 rounded-lg">
              <Download className="w-4 h-4" />
            </button>
            <button type="button" onClick={handleDelete} title="Remove" className="p-1.5 text-red-600 hover:bg-red-50 rounded-lg">
              <Trash2 className="w-4 h-4" />
            </button>
          </div>
        </div>
      ) : (
        <p className="text-xs text-gray-500">No resume uploaded yet. You need one to apply for jobs.</p>
      )}

      <label
        className={`flex items-center justify-center space-x-2 w-full px-4 py-2.5 rounded-xl text-sm font-bold cursor-pointer border-2 border-dashed border-blue-300 text-blue-700 hover:bg-blue-50 transition-colors ${
          uploading ? 'opacity-50 pointer-events-none' : ''
        }`}
      >
        <Upload className="w-4 h-4" />
        <span>{uploading ? 'Uploading...' : profile?.hasResumeFile ? 'Replace Resume' : 'Upload Resume'}</span>
        <input type="file" accept=".pdf,.doc,.docx" className="hidden" onChange={handleUpload} disabled={uploading} />
      </label>
      <p className="text-[11px] text-gray-400">PDF, DOC or DOCX · max {MAX_RESUME_MB} MB</p>

      {msg.text && (
        <p className={`text-xs font-semibold ${msg.type === 'error' ? 'text-red-600' : 'text-green-600'}`}>{msg.text}</p>
      )}
    </div>
  );
};

export default ResumeUpload;
