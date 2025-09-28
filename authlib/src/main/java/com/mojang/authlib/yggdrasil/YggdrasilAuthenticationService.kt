//package com.mojang.authlib.yggdrasil
//
//import com.mojang.authlib.Agent
//import com.mojang.authlib.Environment
//import com.mojang.authlib.EnvironmentParser
//import com.mojang.authlib.GameProfileRepository
//import com.mojang.authlib.HttpAuthenticationService
//import com.mojang.authlib.UserAuthentication
//import com.mojang.authlib.exceptions.*
//import com.mojang.authlib.minecraft.MinecraftSessionService
//import com.mojang.authlib.minecraft.UserApiService
//import com.mojang.authlib.minecraft.client.ObjectMapper
//import com.mojang.authlib.yggdrasil.response.Response
//import org.apache.commons.lang3.StringUtils
//import org.slf4j.LoggerFactory
//import java.io.IOException
//import java.net.Proxy
//import java.net.URL
//
//class YggdrasilAuthenticationService @JvmOverloads constructor(
//    proxy: Proxy,
//    private val clientToken: String? = null,
//    private val environment: Environment = determineEnvironment()
//) : HttpAuthenticationService(proxy) {
//
//    companion object {
//        private val LOGGER = LoggerFactory.getLogger(YggdrasilAuthenticationService::class.java)
//
//        private fun determineEnvironment(): Environment {
//            return EnvironmentParser
//                .getEnvironmentFromProperties()
//                .orElse(YggdrasilEnvironment.PROD.environment)
//        }
//    }
//
//    private val objectMapper: ObjectMapper = ObjectMapper.create()
//    private val servicesKeySet: ServicesKeySet
//
//    init {
//        LOGGER.info("Environment: ${environment.asString()}")
//        val publicKeySetUrl = constantURL("${environment.servicesHost}/publickeys")
//        servicesKeySet = YggdrasilServicesKeyInfo.get(publicKeySetUrl, this)
//    }
//
//    override fun createUserAuthentication(agent: Agent): UserAuthentication {
//        val token = clientToken ?: throw IllegalStateException("Missing client token")
//        return YggdrasilUserAuthentication(this, token, agent, environment)
//    }
//
//    override fun createMinecraftSessionService(): MinecraftSessionService {
//        return YggdrasilMinecraftSessionService(this, environment)
//    }
//
//    override fun createProfileRepository(): GameProfileRepository {
//        return YggdrasilGameProfileRepository(this, environment)
//    }
//
//    fun getServicesKeySet(): ServicesKeySet = servicesKeySet
//
//    @Throws(AuthenticationException::class)
//    protected fun <T : Response> makeRequest(
//        url: URL,
//        input: Any?,
//        classOfT: Class<T>,
//        authentication: String? = null
//    ): T? {
//        return try {
//            val jsonResult = if (input == null) {
//                performGetRequest(url, authentication)
//            } else {
//                performPostRequest(
//                    url,
//                    objectMapper.writeValueAsString(input),
//                    "application/json"
//                )
//            }
//
//            val result: T? = objectMapper.readValue(jsonResult, classOfT)
//
//            if (result != null && StringUtils.isNotBlank(result.error)) {
//                when {
//                    "UserMigratedException" == result.cause ->
//                        throw UserMigratedException(result.errorMessage)
//                    "ForbiddenOperationException" == result.error ->
//                        throw InvalidCredentialsException(result.errorMessage)
//                    "InsufficientPrivilegesException" == result.error ->
//                        throw InsufficientPrivilegesException(result.errorMessage)
//                    "multiplayer.access.banned" == result.error ->
//                        throw UserBannedException()
//                    else ->
//                        throw AuthenticationException(result.errorMessage)
//                }
//            }
//
//            result
//        } catch (e: IOException) {
//            throw AuthenticationUnavailableException("Cannot contact authentication server", e)
//        } catch (e: IllegalStateException) {
//            throw AuthenticationUnavailableException("Cannot contact authentication server", e)
//        } catch (e: MinecraftClientException) {
//            throw AuthenticationUnavailableException("Cannot contact authentication server", e)
//        }
//    }
//
//    @Throws(AuthenticationException::class)
//    fun createUserApiService(accessToken: String): UserApiService {
//        return YggdrasilUserApiService(accessToken, proxy, environment)
//    }
//}