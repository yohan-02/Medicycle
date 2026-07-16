import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Map, MapMarker, useKakaoLoader } from 'react-kakao-maps-sdk';
import axios from 'axios';
import './WasteMapPage.css';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
const DEFAULT_LOCATION = { lat: 36.6509, lng: 127.4950 };
const KAKAO_MAP_KEY = import.meta.env.VITE_KAKAO_MAP_KEY || '52efef3574e29f5b8c549b1f64fa2c4f';

function getDeviceId() {
  let id = sessionStorage.getItem('deviceId');
  if (!id) {
    id = `device-${crypto.randomUUID()}`;
    sessionStorage.setItem('deviceId', id);
  }
  return id;
}

const typeLabels = {
  pharmacy: '약국',
  health_center: '보건소',
  community_center: '주민센터',
};

export default function WasteMapPage() {
  const [loadingKakao, kakaoError] = useKakaoLoader({ appkey: KAKAO_MAP_KEY, libraries: ['services'] });
  const [searchParams] = useSearchParams();
  const logId = searchParams.get('logId');
  const [userLocation, setUserLocation] = useState(DEFAULT_LOCATION);
  const [mapCenter, setMapCenter] = useState(DEFAULT_LOCATION);
  const [filterType, setFilterType] = useState('all');
  const [collectionPoints, setCollectionPoints] = useState([]);
  const [selectedPoint, setSelectedPoint] = useState(null);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [certPhoto, setCertPhoto] = useState(null);
  const [certStatus, setCertStatus] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [isSubmittingCert, setIsSubmittingCert] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const mapRef = useRef(null);

  useEffect(() => {
    if (!navigator.geolocation) return;

    navigator.geolocation.getCurrentPosition(
      (position) => {
        const coords = { lat: position.coords.latitude, lng: position.coords.longitude };
        setUserLocation(coords);
        setMapCenter(coords);
      },
      () => {
        setErrorMessage('현재 위치 권한을 받을 수 없어 청주대 주변을 보여드릴게요.');
        setTimeout(() => setErrorMessage(''), 4000);
      },
      { enableHighAccuracy: true, timeout: 5000 }
    );
  }, []);

  useEffect(() => {
    const fetchPoints = async () => {
      setIsLoading(true);
      try {
        const params = { lat: mapCenter.lat, lng: mapCenter.lng, radius: 2000 };
        if (filterType !== 'all') params.type = filterType;

        const response = await axios.get(`${API_BASE_URL}/api/collection-points`, { params });
        if (response.data.success) {
          setCollectionPoints(response.data.data);
        } else {
          setErrorMessage(response.data.error?.message || '수거함 정보를 불러오지 못했습니다.');
        }
      } catch (error) {
        console.error('collection point load failed', error);
        setErrorMessage('수거함 정보를 불러오지 못했습니다. 백엔드 서버를 확인해주세요.');
      } finally {
        setIsLoading(false);
        setTimeout(() => setErrorMessage(''), 3500);
      }
    };

    fetchPoints();
  }, [mapCenter.lat, mapCenter.lng, filterType]);

  const handleSearch = (event) => {
    event.preventDefault();
    if (!searchKeyword.trim()) return;

    if (loadingKakao || kakaoError || !window.kakao?.maps?.services) {
      setErrorMessage('카카오 지도 SDK가 아직 로드되지 않았습니다.');
      return;
    }

    const places = new window.kakao.maps.services.Places();
    places.keywordSearch(searchKeyword, (data, status) => {
      if (status === window.kakao.maps.services.Status.OK && data.length > 0) {
        const firstResult = { lat: Number(data[0].y), lng: Number(data[0].x) };
        setMapCenter(firstResult);
        setSelectedPoint(null);
      } else {
        setErrorMessage('검색 결과가 없습니다.');
        setTimeout(() => setErrorMessage(''), 3000);
      }
    });
  };

  const moveToCurrentLocation = () => {
    setMapCenter(userLocation);
    setSelectedPoint(null);
  };

  const formatDistance = (meters) => {
    if (meters == null) return '-';
    return meters >= 1000 ? `${(meters / 1000).toFixed(1)}km` : `${meters}m`;
  };

  const handleCertificationSubmit = async () => {
    if (!selectedPoint || !certPhoto) {
      setErrorMessage('인증 사진을 선택해주세요.');
      setTimeout(() => setErrorMessage(''), 3000);
      return;
    }

    setIsSubmittingCert(true);
    setCertStatus('');
    try {
      const formData = new FormData();
      formData.append('photo', certPhoto);
      formData.append('pointId', selectedPoint.pointId);
      formData.append('deviceId', getDeviceId());
      if (logId) formData.append('logId', logId);

      const response = await axios.post(`${API_BASE_URL}/api/certifications`, formData);
      if (response.data.success) {
        setCertStatus(`폐기 인증이 접수되었습니다. 상태: ${response.data.data.status}`);
        setCertPhoto(null);
      } else {
        setErrorMessage(response.data.error?.message || '폐기 인증 접수에 실패했습니다.');
      }
    } catch (error) {
      console.error('certification submit failed', error);
      setErrorMessage('폐기 인증 접수에 실패했습니다. 백엔드 서버를 확인해주세요.');
    } finally {
      setIsSubmittingCert(false);
      setTimeout(() => setErrorMessage(''), 3500);
    }
  };

  return (
    <div className="map-page-container">
      {isLoading && <div className="global-loading-bar" />}
      {errorMessage && <div className="error-toast">{errorMessage}</div>}
      {kakaoError && <div className="error-toast">??? ?? ??? ??????. JavaScript ?? ??? ??? ??????.</div>}

      <div className="top-control-box">
        <form onSubmit={handleSearch} className="search-form">
          <input
            type="text"
            placeholder="동네 이름이나 주소를 검색해보세요"
            value={searchKeyword}
            onChange={(event) => setSearchKeyword(event.target.value)}
            className="search-input"
          />
          <button type="submit" className="search-button">검색</button>
        </form>

        <div className="filter-button-container">
          {[
            { id: 'all', label: '전체' },
            { id: 'pharmacy', label: '약국' },
            { id: 'health_center', label: '보건소' },
            { id: 'community_center', label: '주민센터' },
          ].map((item) => (
            <button
              key={item.id}
              onClick={() => { setFilterType(item.id); setSelectedPoint(null); }}
              className={`filter-chip ${filterType === item.id ? 'active' : ''}`}
            >
              {item.label}
            </button>
          ))}
        </div>
      </div>

      <Map
        ref={mapRef}
        center={mapCenter}
        style={{ width: '100%', height: '100%' }}
        level={4}
        onDragEnd={(map) => {
          setMapCenter({ lat: map.getCenter().getLat(), lng: map.getCenter().getLng() });
        }}
      >
        <MapMarker
          position={userLocation}
          image={{
            src: 'https://t1.daumcdn.net/localimg/localimages/07/mapapidoc/blue_b.png',
            size: { width: 24, height: 24 },
          }}
        />

        {collectionPoints.map((point) => {
          const isFull = point.status === '포화';
          const markerImage = isFull
            ? 'https://t1.daumcdn.net/localimg/localimages/07/mapapidoc/marker_red.png'
            : 'https://t1.daumcdn.net/localimg/localimages/07/mapapidoc/markerStar.png';

          return (
            <MapMarker
              key={point.pointId}
              position={{ lat: point.lat, lng: point.lng }}
              image={{ src: markerImage, size: { width: 26, height: 36 } }}
              onClick={() => { setSelectedPoint(point); setCertStatus(''); setCertPhoto(null); }}
            />
          );
        })}
      </Map>

      <button onClick={moveToCurrentLocation} className="mylocation-button" title="현재 위치로 이동">
        <svg xmlns="http://www.w3.org/2000/svg" style={{ width: '24px', height: '24px', color: '#374151' }} fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      </button>

      {selectedPoint && (
        <div className="bottom-info-sheet">
          <div className="sheet-header">
            <div>
              <h3 className="sheet-title">{selectedPoint.name}</h3>
              <p className="sheet-id">수거함 고유 ID: #{selectedPoint.pointId}</p>
            </div>
            <button onClick={() => setSelectedPoint(null)} className="close-button" aria-label="닫기">
              <svg xmlns="http://www.w3.org/2000/svg" style={{ width: '20px', height: '20px' }} fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <div className="badge-row">
            <span className={`status-badge ${selectedPoint.status === '포화' ? 'full' : 'normal'}`}>
              {selectedPoint.status}
            </span>
            <span className="distance-text">
              현재 위치에서 직선거리 <strong>{formatDistance(selectedPoint.distanceMeters)}</strong>
            </span>
          </div>

          <div className="info-table">
            <div className="info-row">
              <span className="info-label">운영 시간</span>
              <span className="info-value">{selectedPoint.operatingHours}</span>
            </div>
            <div className="info-row">
              <span className="info-label">기관 분류</span>
              <span className="info-value">{typeLabels[selectedPoint.type] || selectedPoint.type}</span>
            </div>
            {selectedPoint.address && (
              <div className="info-row">
                <span className="info-label">주소</span>
                <span className="info-value">{selectedPoint.address}</span>
              </div>
            )}
          </div>

          <div className="certification-box">
            <label className="certification-label" htmlFor="cert-photo">폐기 인증 사진</label>
            <input
              id="cert-photo"
              type="file"
              accept="image/*"
              onChange={(event) => setCertPhoto(event.target.files?.[0] || null)}
            />
            <button
              type="button"
              className="certification-button"
              disabled={isSubmittingCert || !certPhoto}
              onClick={handleCertificationSubmit}
            >
              {isSubmittingCert ? '접수 중...' : '폐기 인증하기'}
            </button>
            {certStatus && <p className="certification-status">{certStatus}</p>}
          </div>
        </div>
      )}
    </div>
  );
}
