package ml.docilealligator.infinityforreddit.error

/*
{
  "fields": [
    "srName"
  ],
  "explanation": "This community name isn't recognizable. Check the spelling and try again.",
  "message": "Bad Request",
  "reason": "BAD_SR_NAME"
}
 */
class ModMailCreateModMailError(
    val fields: Array<String>?,
    val explanation: String?,
    val message: String?,
    val reason: String?
)