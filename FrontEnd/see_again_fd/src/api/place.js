import request from './request'

export function getPlaceList(params) {
  return request({
    url: '/place/list',
    method: 'get',
    params
  })
}

export function getPlaceDetail(placeId) {
  return request({
    url: '/place/detail',
    method: 'get',
    params: { placeId }
  })
}

export function createPlace(data) {
  return request({
    url: '/place/create',
    method: 'post',
    data
  })
}

export function getRecommendedPlaces(params) {
  return request({
    url: '/place/recommended',
    method: 'get',
    params
  })
}

export function getNearbyPlaces(params) {
  return request({
    url: '/place/nearby',
    method: 'get',
    params
  })
}

// 暂未实现
// export function likePlace(placeId) {
//   return request({
//     url: '/place/like',
//     method: 'post',
//     params: { placeId }
//   })
// }

// export function collectPlace(placeId) {
//   return request({
//     url: '/place/collect',
//     method: 'post',
//     params: { placeId }
//   })
// }

export function getPlaceReviews(params) {
  return request({
    url: '/place/review/list',
    method: 'get',
    params
  })
}

export function createPlaceReview(data) {
  return request({
    url: '/place/review/create',
    method: 'post',
    data
  })
}
