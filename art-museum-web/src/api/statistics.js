import request from '@/utils/request'

export function getDashboard() {
  return request.get('/statistics/dashboard')
}

export function getExhibitionStats() {
  return request.get('/statistics/exhibitions')
}

export function getReservationStats() {
  return request.get('/statistics/reservations')
}

export function getArtworkRanking(limit = 10) {
  return request.get('/statistics/artworks/ranking', { params: { limit } })
}
