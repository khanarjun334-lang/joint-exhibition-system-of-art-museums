import request from '@/utils/request'

export function getReservationList(params) {
  return request.get('/reservations', { params })
}

export function getMyReservations(params) {
  return request.get('/reservations/my', { params })
}

export function createReservation(data) {
  return request.post('/reservations', data)
}

export function cancelReservation(id) {
  return request.put(`/reservations/${id}/cancel`)
}

export function checkinReservation(id) {
  return request.put(`/reservations/${id}/checkin`)
}

export function getAvailableDates(exhibitionId) {
  return request.get(`/reservations/exhibitions/${exhibitionId}/available-dates`)
}
