# Automatizar despliegue a Google Cloud Run (GitHub Actions)

Esta guía deja un pipeline reutilizable para cualquier API dockerizada.

## 1) Requisitos previos

- Proyecto de Google Cloud creado.
- Facturación activa en Google Cloud.
- Repositorio en GitHub con esta API.

Links:
- [Google Cloud Console](https://console.cloud.google.com/)
- [Cloud Run](https://console.cloud.google.com/run)
- [Artifact Registry](https://console.cloud.google.com/artifacts)
- [Secret Manager](https://console.cloud.google.com/security/secret-manager)

## 2) Habilitar APIs necesarias

En Cloud Shell:

```bash
gcloud config set project TU_PROJECT_ID
gcloud services enable run.googleapis.com artifactregistry.googleapis.com secretmanager.googleapis.com iam.googleapis.com iamcredentials.googleapis.com cloudbuild.googleapis.com
```

## 3) Crear Artifact Registry (una sola vez)

```bash
gcloud artifacts repositories create legaltech-apis \
  --repository-format=docker \
  --location=us-central1 \
  --description="Repositorio Docker para APIs"
```

## 4) Crear secreto JWT en Secret Manager

```bash
echo -n "c3VwZXItc2VjcmV0LWtleS1jaGFuZ2UtbWUtMTIzNDU2Nzg5MDEyMzQ1Njc4OTA=" | \
gcloud secrets create JWT_SECRET --data-file=-
```

Si ya existe:

```bash
echo -n "c3VwZXItc2VjcmV0LWtleS1jaGFuZ2UtbWUtMTIzNDU2Nzg5MDEyMzQ1Njc4OTA=" | \
gcloud secrets versions add JWT_SECRET --data-file=-
```

## 5) Crear Service Account para despliegues

```bash
gcloud iam service-accounts create github-deployer \
  --display-name="GitHub Cloud Run Deployer"
```

Asigna permisos:

```bash
gcloud projects add-iam-policy-binding TU_PROJECT_ID \
  --member="serviceAccount:github-deployer@TU_PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/run.admin"

gcloud projects add-iam-policy-binding TU_PROJECT_ID \
  --member="serviceAccount:github-deployer@TU_PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/artifactregistry.writer"

gcloud projects add-iam-policy-binding TU_PROJECT_ID \
  --member="serviceAccount:github-deployer@TU_PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/secretmanager.secretAccessor"

gcloud projects add-iam-policy-binding TU_PROJECT_ID \
  --member="serviceAccount:github-deployer@TU_PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/iam.serviceAccountUser"
```

## 6) Configurar Workload Identity Federation (sin llaves JSON)

Sigue la guía oficial:
- [Deploy to Cloud Run with GitHub Actions](https://github.com/google-github-actions/deploy-cloudrun/blob/main/docs/getting-started.md)
- [Workload Identity Federation setup](https://github.com/google-github-actions/auth#setup)

Al final necesitas dos valores:
- `GCP_WORKLOAD_IDENTITY_PROVIDER`
- `GCP_SERVICE_ACCOUNT` (ej: `github-deployer@TU_PROJECT_ID.iam.gserviceaccount.com`)

## 7) Crear secretos en GitHub (Settings > Secrets and variables > Actions)

Agrega estos secretos del repositorio:

- `GCP_PROJECT_ID`: tu project id
- `GCP_WORKLOAD_IDENTITY_PROVIDER`: valor de WIF
- `GCP_SERVICE_ACCOUNT`: service account del deployer

## 8) Workflow de despliegue automático

Archivo ya creado:

`/.github/workflows/deploy-cloudrun.yml`

Qué hace:

1. corre tests de backend (`mvn test`)
2. construye imagen Docker
3. sube imagen a Artifact Registry
4. despliega Cloud Run
5. ejecuta smoke test a `/api/audits/ping`

## 9) Ejecutar despliegue

Dos opciones:

- push a `main` con cambios en `backend/**`
- o ejecutarlo manualmente desde GitHub Actions con **Run workflow**

## 10) Probar backend desplegado

Obtén URL:

```bash
gcloud run services describe legaltech-backend --region us-central1 --format="value(status.url)"
```

Prueba endpoints:

```bash
curl -X GET "TU_URL/api/audits/ping"
```

```bash
curl -X POST "TU_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@legaltech.com","password":"123456"}'
```

```bash
curl -X POST "TU_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@legaltech.com","password":"123456"}'
```

## Reutilizar para cualquier API

Para otra API dockerizada, reutiliza el mismo workflow cambiando:

- `SERVICE_NAME`
- `GAR_REPOSITORY`
- `IMAGE_NAME`
- `WORKDIR`
- variables de entorno/secrets específicas
