import React from 'react';
import { Briefcase } from 'lucide-react';

const Footer = () => {
  return (
    <footer className="bg-gray-900 text-gray-300 mt-auto border-t border-gray-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="flex flex-col md:flex-row justify-between items-center space-y-4 md:space-y-0">
          <div className="flex items-center space-x-2">
            <div className="bg-blue-600 text-white p-1.5 rounded-md">
              <Briefcase className="w-4 h-4" />
            </div>
            <span className="text-lg font-bold text-white tracking-tight">JobConnect</span>
            <span className="text-xs text-gray-500 ml-2">| 3rd Year Computer Science PBL Project</span>
          </div>
          <p className="text-sm text-gray-400">
            Built with Spring Boot 3, PostgreSQL & React.js
          </p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
