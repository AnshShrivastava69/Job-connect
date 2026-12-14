import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { Shield, Users, Briefcase, FileCheck, Layers, CheckCircle2 } from 'lucide-react';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [usersList, setUsersList] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAdminData();
  }, []);

  const fetchAdminData = async () => {
    try {
      const [statsRes, usersRes] = await Promise.all([
        api.get('/admin/stats'),
        api.get('/admin/users?page=0&size=10'),
      ]);

      setStats(statsRes.data.data);
      setUsersList(usersRes.data.data.content || []);
    } catch (err) {
      console.error('Error loading admin stats', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="text-center py-20">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-purple-600 mx-auto"></div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Header */}
      <div className="bg-gradient-to-r from-purple-800 to-indigo-900 rounded-2xl p-8 text-white shadow-md flex items-center space-x-3">
        <Shield className="w-8 h-8 text-purple-300" />
        <div>
          <h1 className="text-2xl font-bold">Admin System Control Panel</h1>
          <p className="text-purple-200 text-sm">Platform metrics & registered user overview</p>
        </div>
      </div>

      {/* Stats Overview */}
      {stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center space-x-4">
            <div className="p-3 bg-blue-100 text-blue-600 rounded-xl">
              <Users className="w-6 h-6" />
            </div>
            <div>
              <span className="text-xs text-gray-400 font-semibold uppercase">Total Users</span>
              <h3 className="text-2xl font-bold text-gray-900">{stats.totalUsers}</h3>
              <p className="text-xs text-gray-500 mt-0.5">
                {stats.totalSeekers} Seekers • {stats.totalEmployers} Employers
              </p>
            </div>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center space-x-4">
            <div className="p-3 bg-indigo-100 text-indigo-600 rounded-xl">
              <Briefcase className="w-6 h-6" />
            </div>
            <div>
              <span className="text-xs text-gray-400 font-semibold uppercase">Total Listings</span>
              <h3 className="text-2xl font-bold text-gray-900">{stats.totalJobListings}</h3>
              <p className="text-xs text-green-600 font-semibold mt-0.5">{stats.openListings} Open Now</p>
            </div>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center space-x-4">
            <div className="p-3 bg-green-100 text-green-600 rounded-xl">
              <FileCheck className="w-6 h-6" />
            </div>
            <div>
              <span className="text-xs text-gray-400 font-semibold uppercase">Total Applications</span>
              <h3 className="text-2xl font-bold text-gray-900">{stats.totalApplications}</h3>
              <p className="text-xs text-gray-500 mt-0.5">Platform engagements</p>
            </div>
          </div>

          <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm flex items-center space-x-4">
            <div className="p-3 bg-purple-100 text-purple-600 rounded-xl">
              <Layers className="w-6 h-6" />
            </div>
            <div>
              <span className="text-xs text-gray-400 font-semibold uppercase">Monolith Status</span>
              <h3 className="text-lg font-bold text-green-600">Healthy</h3>
              <p className="text-xs text-gray-500 mt-0.5">Spring Boot + PostgreSQL</p>
            </div>
          </div>
        </div>
      )}

      {/* Users Table */}
      <div className="bg-white p-6 rounded-2xl border border-gray-100 shadow-sm space-y-4">
        <h3 className="text-lg font-bold text-gray-900 border-b pb-4">Registered Accounts</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="bg-slate-50 text-gray-500 border-b">
                <th className="p-3 font-semibold">User ID</th>
                <th className="p-3 font-semibold">Email</th>
                <th className="p-3 font-semibold">Role</th>
                <th className="p-3 font-semibold">Joined Date</th>
              </tr>
            </thead>
            <tbody>
              {usersList.map((u) => (
                <tr key={u.id} className="border-b hover:bg-slate-50">
                  <td className="p-3 font-mono font-bold text-gray-600">#{u.id}</td>
                  <td className="p-3 font-medium text-gray-900">{u.email}</td>
                  <td className="p-3">
                    <span className="px-2.5 py-1 bg-purple-50 text-purple-700 text-xs font-bold rounded-full border border-purple-200">
                      {u.role}
                    </span>
                  </td>
                  <td className="p-3 text-xs text-gray-500">
                    {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : 'N/A'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
