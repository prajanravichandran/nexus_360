import { useState, useEffect } from 'react'
import { useAuth } from '../context/AuthContext'
import { trustScoreAPI } from '../services/api'
import toast from 'react-hot-toast'
import { useNavigate } from 'react-router-dom'

export default function Dashboard() {
  const { user } = useAuth()
  const [msmeId, setMsmeId] = useState('')
  const [trustScore, setTrustScore] = useState(null)
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const handleGetTrustScore = async () => {
    if (!msmeId) {
      toast.error('Please enter MSME ID')
      return
    }

    setLoading(true)
    try {
      const response = await trustScoreAPI.getTrustScore(msmeId)
      setTrustScore(response.data)
      navigate(`/trust-score/${msmeId}`)
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to fetch trust score')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Dashboard</h1>
        <p className="mt-2 text-gray-600">
          Welcome, {user?.email} ({user?.role})
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">
            Trust Score Lookup
          </h3>
          <div className="flex gap-2">
            <input
              type="number"
              placeholder="Enter MSME ID"
              value={msmeId}
              onChange={(e) => setMsmeId(e.target.value)}
              className="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-primary-500 focus:border-primary-500"
            />
            <button
              onClick={handleGetTrustScore}
              disabled={loading}
              className="px-4 py-2 bg-primary-600 text-white rounded-md hover:bg-primary-700 disabled:opacity-50"
            >
              {loading ? 'Loading...' : 'Get Score'}
            </button>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">
            Quick Stats
          </h3>
          <p className="text-gray-600">View your trust score analytics</p>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-2">
            Services
          </h3>
          <p className="text-gray-600">Access all NEXUS-360 services</p>
        </div>
      </div>

      {trustScore && (
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Trust Score</h2>
          <div className="text-4xl font-bold text-primary-600">
            {(trustScore.finalScore * 100).toFixed(2)}%
          </div>
        </div>
      )}
    </div>
  )
}
