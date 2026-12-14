import React from 'react';
import { Link } from 'react-router-dom';
import { Search, Briefcase, GraduationCap, Building2, CheckCircle2, ArrowRight } from 'lucide-react';

const Home = () => {
  return (
    <div className="space-y-16 py-8">
      {/* Hero Section */}
      <section className="text-center space-y-6 max-w-4xl mx-auto px-4 pt-10">
        <div className="inline-flex items-center space-x-2 bg-blue-50 border border-blue-200 text-blue-700 px-4 py-1.5 rounded-full text-sm font-semibold">
          <span>🚀 Discover College Internships & Entry-Level Jobs</span>
        </div>
        <h1 className="text-4xl sm:text-6xl font-extrabold text-gray-900 tracking-tight leading-tight">
          Connect Your Skills to <br className="hidden sm:inline" />
          <span className="text-blue-600">Real Opportunity</span>
        </h1>
        <p className="text-lg text-gray-600 max-w-2xl mx-auto">
          JobConnect is a full-stack portal matching ambitious students and seekers with top employers offering tech jobs and internships.
        </p>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-4">
          <Link
            to="/jobs"
            className="w-full sm:w-auto bg-blue-600 hover:bg-blue-700 text-white font-bold px-8 py-3.5 rounded-xl shadow-lg hover:shadow-xl transition-all flex items-center justify-center space-x-2"
          >
            <Search className="w-5 h-5" />
            <span>Explore Jobs & Internships</span>
          </Link>
          <Link
            to="/register"
            className="w-full sm:w-auto bg-white hover:bg-gray-50 text-gray-800 font-bold px-8 py-3.5 rounded-xl border border-gray-300 shadow-sm transition-all flex items-center justify-center space-x-2"
          >
            <span>Post a Job</span>
            <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </section>

      {/* Role Cards Section */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
            <div className="w-12 h-12 bg-blue-100 text-blue-600 rounded-xl flex items-center justify-center mb-6">
              <GraduationCap className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-gray-900 mb-3">For Students & Seekers</h3>
            <p className="text-gray-600 text-sm leading-relaxed mb-4">
              Apply to verified tech internships, full-time jobs, build your profile, and track your application status in real time.
            </p>
            <ul className="space-y-2 text-sm text-gray-600">
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>1-Click Easy Application</span>
              </li>
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>Real-Time Status Updates</span>
              </li>
            </ul>
          </div>

          <div className="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
            <div className="w-12 h-12 bg-indigo-100 text-indigo-600 rounded-xl flex items-center justify-center mb-6">
              <Building2 className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-gray-900 mb-3">For Employers</h3>
            <p className="text-gray-600 text-sm leading-relaxed mb-4">
              Post job openings, manage applicants, review candidate profiles, and update candidate statuses effortlessly.
            </p>
            <ul className="space-y-2 text-sm text-gray-600">
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>Post & Manage Openings</span>
              </li>
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>Review & Shortlist Seekers</span>
              </li>
            </ul>
          </div>

          <div className="bg-white p-8 rounded-2xl border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
            <div className="w-12 h-12 bg-purple-100 text-purple-600 rounded-xl flex items-center justify-center mb-6">
              <Briefcase className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-gray-900 mb-3">Full-Stack Monolith Architecture</h3>
            <p className="text-gray-600 text-sm leading-relaxed mb-4">
              Built with modular Spring Boot REST API, Spring Security JWT authentication, JPA Hibernate, PostgreSQL, and React.js.
            </p>
            <ul className="space-y-2 text-sm text-gray-600">
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>Spring Boot 3 + Security</span>
              </li>
              <li className="flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 text-green-500" />
                <span>PostgreSQL DB Engine</span>
              </li>
            </ul>
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;
