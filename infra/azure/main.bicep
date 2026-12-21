// TechStore Phase 4 - Azure (learning/portfolio, demo data only)
// One resource group so teardown is a single delete. No secrets in git:
// postgresAdminPassword is passed at deploy time from an env var.
@description('Azure region')
param location string = 'indiasouthcentral'
@description('Suffix to make globally-unique names (ACR, PostgreSQL). Lowercase letters/digits.')
param suffix string
@description('PostgreSQL admin user')
param postgresAdminUser string = 'techstoreadmin'
@secure()
@description('PostgreSQL admin password (from env var, never committed)')
param postgresAdminPassword string
@description('AKS Kubernetes version (listed in indiasouthcentral 2026-12-20: 1.31-1.37)')
param kubernetesVersion string = '1.34'
@description('AKS node VM size. Standard_B2ms = 2 vCPU / 8 GiB, smallest viable for 8 JVMs + Kafka + frontend.')
param nodeVmSize string = 'Standard_B2ms'

var acrName = 'techstoreacr${suffix}'
var aksName = 'techstore-aks'
var pgName = 'techstore-pg-${suffix}'
var tags = { project: 'techstore', purpose: 'learning-portfolio', owner: 'loganathan' }

resource acr 'Microsoft.ContainerRegistry/registries@2023-07-01' = {
  name: acrName
  location: location
  tags: tags
  sku: { name: 'Basic' }
  properties: { adminUserEnabled: false }
}

resource aks 'Microsoft.ContainerService/managedClusters@2024-02-01' = {
  name: aksName
  location: location
  tags: tags
  sku: { name: 'Base', tier: 'Free' }
  identity: { type: 'SystemAssigned' }
  properties: {
    dnsPrefix: 'techstore-${suffix}'
    kubernetesVersion: kubernetesVersion
    agentPoolProfiles: [
      {
        name: 'nodepool1'
        count: 1
        vmSize: nodeVmSize
        osType: 'Linux'
        mode: 'System'
        osDiskType: 'Managed'
        osDiskSizeGB: 30
      }
    ]
    networkProfile: { networkPlugin: 'azure', loadBalancerSku: 'standard' }
    ingressProfile: { webAppRouting: { enabled: true } }
  }
}

resource pg 'Microsoft.DBforPostgreSQL/flexibleServers@2023-06-01-preview' = {
  name: pgName
  location: location
  tags: tags
  sku: { name: 'Standard_B1ms', tier: 'Burstable' }
  properties: {
    version: '17'
    administratorLogin: postgresAdminUser
    administratorLoginPassword: postgresAdminPassword
    storage: { storageSizeGB: 32 }
    backup: { backupRetentionDays: 7, geoRedundantBackup: 'Disabled' }
    highAvailability: { mode: 'Disabled' }
    authConfig: { passwordAuth: 'Enabled', activeDirectoryAuth: 'Disabled' }
  }
}

// Allow Azure services (AKS egress) to reach PostgreSQL. Demo only;
// production would use VNet integration / private endpoint.
resource pgFwAzure 'Microsoft.DBforPostgreSQL/flexibleServers/firewallRules@2023-06-01-preview' = {
  parent: pg
  name: 'AllowAzureServices'
  properties: { startIpAddress: '0.0.0.0', endIpAddress: '0.0.0.0' }
}

var databases = ['catalog_db', 'customer_db', 'cart_db', 'inventory_db', 'order_db', 'payment_db']
resource pgDbs 'Microsoft.DBforPostgreSQL/flexibleServers/databases@2023-06-01-preview' = [for db in databases: {
  parent: pg
  name: db
  properties: { charset: 'UTF8', collation: 'en_US.utf8' }
}]

output acrName string = acr.name
output acrLoginServer string = acr.properties.loginServer
output aksName string = aks.name
output postgresFqdn string = pg.properties.fullyQualifiedDomainName
output postgresAdminUser string = postgresAdminUser
