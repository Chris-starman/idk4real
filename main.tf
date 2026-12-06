terraform {
  required_providers {
    kubernetes = {
      source = "hashicorp/kubernetes"
    }
  }
}

provider "kubernetes" {
  config_path = pathexpand("~/.kube/config")
}

resource "kubernetes_deployment_v1" "app" {
  metadata {
    name = "idk4real-server"
    labels = {
      app = "idk4real-server"
    }
  }

  spec {
    replicas = 1

    selector {
      match_labels = {
        app = "idk4real-server"
      }
    }

    template {
      metadata {
        labels = {
          app = "idk4real-server"
        }
      }

      spec {
        automount_service_account_token = false
        enable_service_links            = false

        container {
          name              = "server"
          image             = "idk4real-server:latest"
          image_pull_policy = "Never"

          port {
            name           = "http"
            container_port = 8080
          }

          env {
            name  = "APP_LOG_LEVEL"
            value = "INFO"
          }
        }
      }
    }
  }
}

resource "kubernetes_service_v1" "app" {
  metadata {
    name = "idk4real-server"
  }

  spec {
    selector = {
      app = "idk4real-server"
    }

    type = "NodePort"

    port {
      name        = "http"
      port        = 8080
      target_port = "8080"
      node_port   = 31111
    }
  }
}
