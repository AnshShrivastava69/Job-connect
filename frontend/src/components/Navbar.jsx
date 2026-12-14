import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Briefcase, User, LogOut, Shield, LayoutDashboard, PlusCircle } from 'lucide-react';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="bg-white border-b border-gray-200 sticky top-0 z-50 shadow-sm">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          <div className="flex items-center space-x-3">
            <Link to="/" className="flex items-center space-x-2">
              <div className="bg-blue-600 text-white p-2 rounded-lg font-bold">
                <Briefcase className="w-5 h-5" />
              </div>
              <span className="text-xl font-bold text-gray-900 tracking-tight">
                Job<span className="text-blue-600">Connect</span>
              </span>
            </Link>

            <div className="hidden md:flex items-center space-x-6 ml-8">
              <Link to="/jobs" className="text-gray-600 hover:text-blue-600 font-medium transition-colors">
                Browse Jobs & Internships
              </Link>
            </div>
          </div>

          <div className="flex items-center space-x-4">
            <Link to="/jobs" className="md:hidden text-sm font-semibold text-gray-700 hover:text-blue-600">
              Jobs
            </Link>
            {user ? (
              <div className="flex items-center space-x-4">
                {user.role === 'ROLE_SEEKER' && (
                  <Link
                    to="/seeker-dashboard"
                    className="flex items-center space-x-1 text-gray-700 hover:text-blue-600 font-medium px-3 py-2 rounded-md hover:bg-gray-50"
                  >
                    <LayoutDashboard className="w-4 h-4" />
                    <span>My Dashboard</span>
                  </Link>
                )}

                {user.role === 'ROLE_SEEKER' && (
                  <Link
                    to="/profile"
                    className="flex items-center space-x-1 text-gray-700 hover:text-blue-600 font-medium px-3 py-2 rounded-md hover:bg-gray-50"
                  >
                    <User className="w-4 h-4" />
                    <span>My Profile</span>
                  </Link>
                )}

                {user.role === 'ROLE_EMPLOYER' && (
                  <Link
                    to="/employer-dashboard"
                    className="flex items-center space-x-1 text-gray-700 hover:text-blue-600 font-medium px-3 py-2 rounded-md hover:bg-gray-50"
                  >
                    <LayoutDashboard className="w-4 h-4" />
                    <span>Employer Portal</span>
                  </Link>
                )}

                {user.role === 'ROLE_ADMIN' && (
                  <Link
                    to="/admin-dashboard"
                    className="flex items-center space-x-1 text-purple-700 hover:text-purple-900 font-medium px-3 py-2 rounded-md bg-purple-50"
                  >
                    <Shield className="w-4 h-4" />
                    <span>Admin Panel</span>
                  </Link>
                )}

                <span className="text-sm font-semibold px-2.5 py-1 rounded-full bg-blue-50 text-blue-700 border border-blue-100">
                  {user.email.split('@')[0]}
                </span>

                <button
                  onClick={handleLogout}
                  className="flex items-center space-x-1 text-gray-500 hover:text-red-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  <LogOut className="w-4 h-4" />
                  <span>Logout</span>
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-3">
                <Link
                  to="/login"
                  className="text-gray-700 hover:text-blue-600 font-medium px-4 py-2 text-sm transition-colors"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  className="bg-blue-600 hover:bg-blue-700 text-white font-semibold px-4 py-2 rounded-lg text-sm shadow-sm transition-all"
                >
                  Get Started
                </Link>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
