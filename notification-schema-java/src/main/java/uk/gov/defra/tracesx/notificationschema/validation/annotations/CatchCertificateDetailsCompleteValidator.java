package uk.gov.defra.tracesx.notificationschema.validation.annotations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import uk.gov.defra.tracesx.notificationschema.representation.CatchCertificateAttachment;
import uk.gov.defra.tracesx.notificationschema.representation.Commodities;
import uk.gov.defra.tracesx.notificationschema.representation.PartOne;
import uk.gov.defra.tracesx.notificationschema.representation.VeterinaryInformation;

/**
 * Every uploaded catch certificate attachment needs details for each of the catch certificates it
 * holds: without them the CHED-P can't show the catch certificate reference or issue date. Only
 * applies while the consignment has a commodity that needs a catch certificate: attachments left
 * over after removing the fishery products don't block submission.
 */
public class CatchCertificateDetailsCompleteValidator
    implements ConstraintValidator<CatchCertificateDetailsComplete, PartOne> {

  @Override
  public boolean isValid(PartOne partOne, ConstraintValidatorContext constraintValidatorContext) {
    if (partOne == null || Boolean.FALSE.equals(partOne.getIsCatchCertificateRequired())
        || !hasCommodityNeedingCatchCertificate(partOne)) {
      return true;
    }
    return Optional.ofNullable(partOne.getVeterinaryInformation())
        .map(VeterinaryInformation::getCatchCertificateAttachments)
        .orElse(List.of())
        .stream()
        .filter(Objects::nonNull)
        .allMatch(CatchCertificateDetailsCompleteValidator::hasDetailsForEachCertificate);
  }

  private static boolean hasCommodityNeedingCatchCertificate(PartOne partOne) {
    return Optional.ofNullable(partOne.getCommodities())
        .map(Commodities::getCommodityComplement)
        .orElse(List.of())
        .stream()
        .anyMatch(IsCatchCertificateRequiredValidator::isNonSpsIuuCommodity);
  }

  private static boolean hasDetailsForEachCertificate(CatchCertificateAttachment attachment) {
    // An attachment holds at least one catch certificate, even before the number is given
    int numberOfCatchCertificates =
        Math.max(Optional.ofNullable(attachment.getNumberOfCatchCertificates()).orElse(1), 1);
    int numberOfDetails = Optional.ofNullable(attachment.getCatchCertificateDetails())
        .map(List::size)
        .orElse(0);
    return numberOfDetails >= numberOfCatchCertificates;
  }
}
