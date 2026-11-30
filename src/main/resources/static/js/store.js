// Data access layer. This is the ONLY file that talks to the backend.
// Delivery 2: every function calls the Spring Boot REST API with fetch.
// URLs are relative (/api/...), because Spring Boot serves this frontend too.
// Data shapes are the same as seed.json. On failure every function throws an ApiError
// with the API error body: { status, message, errors: [{ field, message }] }.

import { t } from "./strings.js";

const API = "/api";

/** Error thrown by store functions, with the same fields as the API error body. */
export class ApiError extends Error {
  constructor(status, message, errors = []) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.errors = errors;
  }
}

// ---------- internal helpers ----------

/**
 * Sends one HTTP request to the API and returns the parsed JSON (or null for 204).
 * Any status other than 2xx becomes an ApiError with the body the server sent.
 */
async function request(method, path, body) {
  const options = { method, headers: { Accept: "application/json" } };
  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(API + path, options);
  } catch {
    throw new ApiError(0, t("common.loadError"));
  }

  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(data?.status ?? response.status, data?.message || t("common.unexpectedError"), data?.errors ?? []);
  }
  return data;
}

function cleanText(value) {
  if (value == null) return null;
  const trimmed = String(value).trim();
  return trimmed === "" ? null : trimmed;
}

// ---------- countries (fixed list) ----------

export async function getCountries() {
  return request("GET", "/countries");
}

// ---------- themes ----------

export async function getThemes() {
  return request("GET", "/themes");
}

/** Creates a theme. The API answers 409 if the name already exists (ignoring case). */
export async function saveTheme(theme) {
  return request("POST", "/themes", { name: cleanText(theme.name) });
}

// ---------- authors ----------

export async function getAuthors() {
  return request("GET", "/authors");
}

export async function getAuthor(id) {
  return request("GET", `/authors/${id}`);
}

/** Creates an author (POST) or updates one (PUT) when it has an id. */
export async function saveAuthor(author) {
  const body = {
    name: cleanText(author.name),
    countryId: author.countryId ?? null,
    birthDate: cleanText(author.birthDate),
    deathDate: cleanText(author.deathDate),
  };
  return author.id == null ? request("POST", "/authors", body) : request("PUT", `/authors/${author.id}`, body);
}

/** Deletes an author. The API answers 409 if the author is linked to any book (FR-01). */
export async function deleteAuthor(id) {
  await request("DELETE", `/authors/${id}`);
}

// ---------- books ----------

export async function getBooks() {
  return request("GET", "/books");
}

export async function getBook(id) {
  return request("GET", `/books/${id}`);
}

export async function saveBook(book) {
  const body = {
    title: cleanText(book.title),
    authorIds: [...(book.authorIds ?? [])],
    publicationYear: book.publicationYear ?? null,
    form: book.form ?? null,
    mode: book.mode ?? null,
    content: book.content ?? null,
    themeIds: [...(book.themeIds ?? [])],
  };
  return book.id == null ? request("POST", "/books", body) : request("PUT", `/books/${book.id}`, body);
}

/** Deletes a book. The API also deletes all of its readings. */
export async function deleteBook(id) {
  await request("DELETE", `/books/${id}`);
}

// ---------- readings ----------

export async function getReadings() {
  return request("GET", "/readings");
}

export async function getReadingsByBook(bookId) {
  return request("GET", `/books/${bookId}/readings`);
}

export async function getReading(id) {
  return request("GET", `/readings/${id}`);
}

/** Adds a reading to its book (POST /books/{bookId}/readings) or updates one (PUT /readings/{id}). */
export async function saveReading(reading) {
  const body = {
    bookId: reading.bookId == null ? null : Number(reading.bookId),
    status: reading.status ?? null,
    yearRead: reading.yearRead ?? null,
    grade: reading.grade ?? null,
    recommendedBy: cleanText(reading.recommendedBy),
    priority: reading.priority ?? null,
    notes: cleanText(reading.notes),
  };
  if (reading.id != null) return request("PUT", `/readings/${reading.id}`, body);
  if (body.bookId == null) {
    throw new ApiError(400, t("validation.failed"), [{ field: "bookId", message: t("validation.bookRequired") }]);
  }
  return request("POST", `/books/${body.bookId}/readings`, body);
}

export async function deleteReading(id) {
  await request("DELETE", `/readings/${id}`);
}

// ---------- reset (FR-07) ----------

/** Deletes all data on the server and loads the seed again. */
export async function resetData() {
  await request("POST", "/reset");
}
