import { useState } from "react";
import { useNavigate } from "react-router-dom";
import Button from "../components/Button";
import Card from "../components/Card";
import PageHeader from "../components/PageHeader";
import Spinner from "../components/Spinner";
import { colors, font, radius, spacing } from "../styles/theme";

const API_BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

function getDeviceId() {
  let id = sessionStorage.getItem("deviceId");
  if (!id) {
    id = `device-${crypto.randomUUID()}`;
    sessionStorage.setItem("deviceId", id);
  }
  return id;
}

const formLabels = {
  pill: { emoji: "💊", label: "알약" },
  powder: { emoji: "🧂", label: "가루약" },
  liquid: { emoji: "🧴", label: "물약" },
  ointment: { emoji: "🧴", label: "연고" },
};

function RecognitionPage() {
  const [imageFile, setImageFile] = useState(null);
  const [imagePreview, setImagePreview] = useState(null);
  const [result, setResult] = useState(null);
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [errorMessage, setErrorMessage] = useState(null);
  const [showPicker, setShowPicker] = useState(false);
  const navigate = useNavigate();

  const handleFileChange = (event) => {
    const file = event.target.files[0];
    if (!file) return;

    const validTypes = ["image/jpeg", "image/png", "image/jpg", "image/heic", "image/heif", "image/webp"];
    if (!validTypes.includes(file.type)) {
      setErrorMessage(`지원하지 않는 이미지 형식입니다. (${file.type || "형식 없음"})`);
      return;
    }

    if (file.size > 10 * 1024 * 1024) {
      setErrorMessage("이미지 용량은 10MB 이하만 가능합니다.");
      return;
    }

    setErrorMessage(null);
    setImageFile(file);
    setImagePreview(URL.createObjectURL(file));
    setResult(null);
  };

  const handleAnalyze = async () => {
    if (!imageFile) {
      setErrorMessage("분석할 사진을 먼저 선택해주세요.");
      return;
    }

    setIsAnalyzing(true);
    setErrorMessage(null);
    try {
      const formData = new FormData();
      formData.append("image", imageFile);
      formData.append("deviceId", getDeviceId());

      const response = await fetch(`${API_BASE_URL}/api/recognition`, {
        method: "POST",
        body: formData,
      });
      const json = await response.json();

      if (json.success) {
        setResult(json.data);
      } else {
        setErrorMessage(json.error?.message || "의약품 인식에 실패했습니다.");
      }
    } catch {
      setErrorMessage("인식 중 문제가 발생했어요. 백엔드 서버를 확인해주세요.");
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleManualSelect = async (form) => {
    try {
      await fetch(`${API_BASE_URL}/api/recognition/${result.logId}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ manualType: "일반약", manualForm: form }),
      });
    } finally {
      navigate(`/guide?form=${form}&logId=${result.logId}`);
    }
  };

  const handleGoToGuide = () => {
    navigate(`/guide?form=${result.form}&logId=${result.logId}`);
  };

  return (
    <div style={{ padding: spacing.lg, maxWidth: 480, margin: "0 auto" }}>
      <PageHeader title="의약품 인식" subtitle="사진을 촬영하면 AI가 제형을 분석해요" />

      <button
        onClick={() => setShowPicker(true)}
        style={{
          display: "block",
          width: "100%",
          padding: "16px",
          borderRadius: radius.md,
          border: `1.5px dashed ${colors.primary}`,
          color: colors.primary,
          fontSize: font.size.base,
          fontWeight: 600,
          cursor: "pointer",
          textAlign: "center",
          background: "none",
        }}
      >
        사진 선택하기
      </button>

      {showPicker && (
        <>
          <div
            onClick={() => setShowPicker(false)}
            style={{ position: "fixed", inset: 0, background: "rgba(0,0,0,0.4)", zIndex: 10 }}
          />
          <div style={{
            position: "fixed",
            bottom: 0,
            left: 0,
            right: 0,
            background: "#fff",
            borderRadius: "20px 20px 0 0",
            padding: "24px 20px 40px",
            zIndex: 11,
          }}>
            <p style={{ margin: "0 0 16px", fontWeight: 700, fontSize: font.size.lg }}>사진 선택</p>

            <label className="file-option">
              카메라로 촬영하기
              <input type="file" accept="image/*" capture="environment" onChange={(event) => { handleFileChange(event); setShowPicker(false); }} style={{ display: "none" }} />
            </label>

            <div style={{ height: 1, background: colors.border }} />

            <label className="file-option">
              갤러리에서 선택
              <input type="file" accept="image/*" onChange={(event) => { handleFileChange(event); setShowPicker(false); }} style={{ display: "none" }} />
            </label>

            <div style={{ height: 1, background: colors.border }} />

            <button
              onClick={() => setShowPicker(false)}
              style={{ display: "block", width: "100%", marginTop: 16, padding: "14px 0", border: "none", background: "none", color: colors.textGray, fontSize: font.size.base, cursor: "pointer" }}
            >
              취소
            </button>
          </div>
        </>
      )}

      {errorMessage && (
        <Card>
          <p style={{ color: colors.danger, margin: 0 }}>{errorMessage}</p>
        </Card>
      )}

      {imagePreview && (
        <div style={{ marginTop: spacing.md }}>
          <img src={imagePreview} alt="미리보기" style={{ width: "100%", maxWidth: 280, borderRadius: radius.md, border: `1px solid ${colors.border}`, display: "block" }} />
          <div style={{ marginTop: spacing.md }}>
            <Button onClick={handleAnalyze} disabled={isAnalyzing}>
              {isAnalyzing && <Spinner />}
              {isAnalyzing ? "분석 중..." : "분석하기"}
            </Button>
          </div>
        </div>
      )}

      {result && result.form !== "unknown" && (
        <Card>
          <p style={{ fontSize: font.size.lg, margin: 0 }}>
            {formLabels[result.form]?.emoji} <strong>{formLabels[result.form]?.label}</strong>
          </p>
          <p style={{ color: colors.textGray, fontSize: font.size.sm, marginTop: 4 }}>
            신뢰도 {Math.round(result.confidence * 100)}%
          </p>
          <div style={{ marginTop: spacing.md }}>
            <Button onClick={handleGoToGuide}>폐기 방법 확인하기</Button>
          </div>
        </Card>
      )}

      {result && result.form === "unknown" && (
        <Card>
          <p style={{ margin: 0 }}>제형을 정확히 인식하지 못했어요. 직접 선택해주세요.</p>
          <div style={{ display: "flex", gap: spacing.sm, flexWrap: "wrap", marginTop: spacing.md }}>
            {Object.entries(formLabels).map(([key, { emoji, label }]) => (
              <Button key={key} variant="outline" onClick={() => handleManualSelect(key)}>
                {emoji} {label}
              </Button>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
}

export default RecognitionPage;
