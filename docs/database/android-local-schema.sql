-- Design for Room entities/migrations, not wired into the Android application yet.
-- Enable foreign keys on each SQLite connection. No server credentials are stored here.
PRAGMA foreign_keys = ON;

CREATE TABLE AccountScope (
  accountId TEXT PRIMARY KEY NOT NULL
);
CREATE TABLE CachedContent (
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  courseId TEXT NOT NULL,
  resourceType TEXT NOT NULL,
  resourceId TEXT NOT NULL,
  contentVersion INTEGER NOT NULL CHECK (contentVersion > 0),
  contentJson TEXT NOT NULL,
  fetchedAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, courseId, resourceType, resourceId, contentVersion)
);
CREATE TABLE WritingDraft (
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  courseId TEXT NOT NULL,
  exerciseId TEXT NOT NULL,
  contentVersion INTEGER NOT NULL CHECK (contentVersion > 0),
  text TEXT NOT NULL DEFAULT '',
  updatedAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, courseId, exerciseId, contentVersion)
);
CREATE TABLE SpeakingRecording (
  id TEXT PRIMARY KEY NOT NULL,
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  courseId TEXT NOT NULL,
  exerciseId TEXT NOT NULL,
  contentVersion INTEGER NOT NULL CHECK (contentVersion > 0),
  relativeFilePath TEXT NOT NULL UNIQUE,
  durationMs INTEGER NOT NULL CHECK (durationMs BETWEEN 1 AND 300000),
  createdAt INTEGER NOT NULL
);
CREATE INDEX SpeakingRecordingContext ON SpeakingRecording(accountId, courseId, exerciseId, contentVersion);
CREATE TABLE LookupHistory (
  id TEXT PRIMARY KEY NOT NULL,
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  languageCode TEXT NOT NULL,
  query TEXT NOT NULL,
  lexemeId TEXT,
  lookedUpAt INTEGER NOT NULL
);
CREATE INDEX LookupHistoryRecent ON LookupHistory(accountId, languageCode, lookedUpAt);
CREATE TABLE OcrHistory (
  id TEXT PRIMARY KEY NOT NULL,
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  languageCode TEXT NOT NULL,
  recognizedText TEXT NOT NULL,
  selectedText TEXT,
  createdAt INTEGER NOT NULL
);
CREATE INDEX OcrHistoryRecent ON OcrHistory(accountId, createdAt);
CREATE TABLE LessonDraft (
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  courseId TEXT NOT NULL,
  lessonId TEXT NOT NULL,
  contentVersion INTEGER NOT NULL CHECK (contentVersion > 0),
  answersJson TEXT NOT NULL,
  questionPosition INTEGER NOT NULL CHECK (questionPosition >= 0),
  clientRequestId TEXT NOT NULL,
  updatedAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, courseId, lessonId, contentVersion)
);
CREATE TABLE PlanCache (
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  planId TEXT NOT NULL,
  courseId TEXT NOT NULL,
  version INTEGER NOT NULL CHECK (version > 0),
  planJson TEXT NOT NULL,
  fetchedAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, planId)
);
CREATE TABLE AssessmentDraft (
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  attemptId TEXT NOT NULL,
  itemId TEXT NOT NULL,
  courseId TEXT NOT NULL,
  serverVersion INTEGER NOT NULL DEFAULT 0 CHECK (serverVersion >= 0),
  answerJson TEXT,
  relativeFilePath TEXT,
  mediaId TEXT,
  uploadState TEXT NOT NULL DEFAULT 'local' CHECK (uploadState IN ('local','uploading','ready','failed')),
  updatedAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, attemptId, itemId)
);
CREATE TABLE DisplayedNotification (
  eventKey TEXT PRIMARY KEY NOT NULL,
  accountId TEXT NOT NULL REFERENCES AccountScope(accountId) ON DELETE CASCADE,
  displayedAt INTEGER NOT NULL
);
-- Remains after local logout; contains IDs only, no auth or push tokens.
CREATE TABLE PendingDeviceRevocation (
  accountId TEXT NOT NULL,
  deviceId TEXT NOT NULL,
  createdAt INTEGER NOT NULL,
  PRIMARY KEY (accountId, deviceId)
);
-- All INTEGER timestamps are Unix epoch milliseconds UTC.
-- Remove files explicitly before/after account cleanup with retry; FK cannot remove physical files.
-- No offline grading/SRS submission queue. Never cache answer keys or unreleased exam content.
