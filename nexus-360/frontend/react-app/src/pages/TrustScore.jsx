import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { trustScoreAPI } from '../services/api'
import toast from 'react-hot-toast'

export default function TrustScore() {
  const { msmeId } = useParams()
  const [trustScore, setTrustScore] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetchTrustScore()
  }, [msmeId])

  const fetchTrustScore = async () => {
    setLoading(true)
    try {
      const response = await trustScoreAPI.getTrustScore(msmeId)
      setTrustScore(response.data)
    } catch (error) {
      toast.error('Failed to fetch trust score')
    } finally {
      setLoading(false)
    }
  }

  const getScoreColor = (score) => {
    if (score >= 0.7) return 'text-green-600'
    if (score >= 0.5) return 'text-yellow-600'
    return 'text-red-600'
  }

  const getScoreBgColor = (score) => {
    if (score >= 0.7) return 'bg-green-100'
    if (score >= 0.5) return 'bg-yellow-100'
    return 'bg-red-100'
  }

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="text-center">Loading...</div>
      </div>
    )
  }

  if (!trustScore) {
    return (
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="text-center text-red-600">Trust score not found</div>
      </div>
    )
  }

  const scoreComponents = [
    { label: 'Financial Health', value: trustScore.financialHealth, weight: 0.30 },
    { label: 'Online Reputation', value: trustScore.onlineReputation, weight: 0.20 },
    { label: 'Compliance Score', value: trustScore.complianceScore, weight: 0.15 },
    { label: 'Relationship Risk', value: trustScore.relationshipRisk, weight: 0.15 },
    { label: 'Geo Activity', value: trustScore.geoActivity, weight: 0.10 },
    { label: 'Stability Index', value: trustScore.stabilityIndex, weight: 0.10 },
  ]

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Trust Score Details</h1>
        <p className="mt-2 text-gray-600">MSME ID: {msmeId}</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        <div className="lg:col-span-2 bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Score Components</h2>
          <div className="space-y-4">
            {scoreComponents.map((component, index) => (
              <div key={index}>
                <div className="flex justify-between mb-1">
                  <span className="text-sm font-medium text-gray-700">
                    {component.label}
                  </span>
                  <span className="text-sm font-semibold text-gray-900">
                    {(component.value * 100).toFixed(2)}%
                  </span>
                </div>
                <div className="w-full bg-gray-200 rounded-full h-2.5">
                  <div
                    className={`h-2.5 rounded-full ${getScoreBgColor(component.value)}`}
                    style={{ width: `${component.value * 100}%` }}
                  ></div>
                </div>
                <div className="text-xs text-gray-500 mt-1">
                  Weight: {(component.weight * 100).toFixed(0)}%
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-bold text-gray-900 mb-4">Final Score</h2>
          <div className="text-center">
            <div className={`text-6xl font-bold ${getScoreColor(trustScore.finalScore)} mb-2`}>
              {(trustScore.finalScore * 100).toFixed(2)}
            </div>
            <div className="text-2xl text-gray-600 mb-4">out of 100</div>
            <div className={`inline-block px-4 py-2 rounded-full ${getScoreBgColor(trustScore.finalScore)}`}>
              <span className={`text-sm font-semibold ${getScoreColor(trustScore.finalScore)}`}>
                {trustScore.finalScore >= 0.7 ? 'High Trust' : trustScore.finalScore >= 0.5 ? 'Medium Trust' : 'Low Trust'}
              </span>
            </div>
          </div>
          <div className="mt-6 text-sm text-gray-600">
            <p>Calculated at: {new Date(trustScore.calculatedAt).toLocaleString()}</p>
            <p>Status: {trustScore.status}</p>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-lg shadow p-6">
        <h2 className="text-xl font-bold text-gray-900 mb-4">Score Formula</h2>
        <div className="bg-gray-50 p-4 rounded-lg font-mono text-sm">
          <p>TrustScore = 0.30 × FinancialHealth + 0.20 × OnlineReputation +</p>
          <p>0.15 × ComplianceScore + 0.15 × RelationshipRisk +</p>
          <p>0.10 × GeoActivity + 0.10 × StabilityIndex</p>
        </div>
      </div>
    </div>
  )
}
